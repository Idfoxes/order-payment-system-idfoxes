package dev.sorokin.domain.service;

import dev.sorokin.api.payment.AuthorizationStatus;
import dev.sorokin.api.payment.AuthorizePaymentRequestDto;
import dev.sorokin.api.payment.CapturePaymentRequestDto;
import dev.sorokin.api.warehouse.CalculatePricingRequestDto;
import dev.sorokin.domain.task.PaymentTasksEntity;
import dev.sorokin.domain.task.PaymentTasksRepository;
import dev.sorokin.domain.enums.PaymentStatus;
import dev.sorokin.domain.enums.TaskStatus;
import dev.sorokin.domain.enums.TaskStep;
import dev.sorokin.domain.order.OrderJpaRepository;
import dev.sorokin.stub_client.warehouse.WarehouseStubClient;
import dev.sorokin.stub_client.payment.PaymentStubClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class DispatcherService  {

    private final PaymentTasksRepository tasksRepository;
    private final OrderJpaRepository orderRepository;
    private final PaymentStubClient paymentStubClient;
    private final WarehouseStubClient warehouseStubClient;

    private static final int MAX_ATTEMPTS = 5;

    @Transactional
    public void processTask(PaymentTasksEntity task) {
        log.info("Starting processing task id={}, orderId={}, step={}",
                task.getId(), task.getOrderId(), task.getTaskStep());

        try {
            boolean succeeded = processBusinessTask(task);

            if (succeeded) {
                task.setTaskStatus(TaskStatus.SUCCEEDED);
                task.setLockedUntil(null);
                tasksRepository.save(task);
                log.info("Task {} succeeded", task.getId());
            } else {
                handleRetryableFailure(task, "processing returned false");
            }
        } catch (Exception ex) {
            log.error("Exception during processing task {}: {}", task.getId(), ex.getMessage(), ex);
            handleRetryableFailure(task, ex.getMessage());
        }
    }

    private boolean processBusinessTask(PaymentTasksEntity task) {
        var orderOpt = orderRepository.findById(task.getOrderId());
        if (orderOpt.isEmpty()) {
            log.error("Order not found for task {}, orderId={}", task.getId(), task.getOrderId());
            return false;
        }
        var order = orderOpt.get();

        try {
            log.info("Processing AUTH step for order {}", order.getId());
            task.setTaskStep(TaskStep.AUTH);
            tasksRepository.save(task);

            var authRequest = new AuthorizePaymentRequestDto(
                    order.getCustomerId(),
                    order.getClientEstimate()
            );

            var authResponse = paymentStubClient.authorize(authRequest);
            log.info("Auth response for order {}: status={}, authId={}",
                    order.getId(), authResponse.status(), authResponse.authorizationId());

            if (authResponse.status() != AuthorizationStatus.AUTHORIZED) {
                order.setPaymentStatus(PaymentStatus.AUTHORIZATION_FAILED);
                order.setFailureReason(authResponse.message());
                order.setAuthorizedAmount(null);
                orderRepository.save(order);
                log.warn("Authorization failed for order {}: {}", order.getId(), authResponse.message());
                return false;
            }

            order.setAuthorizedAmount(authResponse.authorizedAmount());
            orderRepository.save(order);
            log.info("Authorization successful for order {}, amount={}",
                    order.getId(), authResponse.authorizedAmount());

            log.info("Processing REPRICE step for order {}", order.getId());
            task.setTaskStep(TaskStep.REPRICE);
            tasksRepository.save(task);

            var priceRequest = new CalculatePricingRequestDto(order.getId());
            var finalAmount = warehouseStubClient.calculatePrice(priceRequest);

            if (finalAmount == null) {
                log.error("Warehouse returned null final amount for order {}", order.getId());
                handleRetryableFailure(task, "Warehouse returned null final amount");
                return false;
            }

            order.setFinalAmount(finalAmount);
            orderRepository.save(order);
            log.info("Price calculated for order {}: finalAmount={}", order.getId(), finalAmount);

            if (finalAmount.compareTo(order.getAuthorizedAmount()) > 0) {
                log.warn("Price increased for order {}: authorized={}, final={}",
                        order.getId(), order.getAuthorizedAmount(), finalAmount);

                order.setPaymentStatus(PaymentStatus.PRICE_CHANGED_FAILED);
                order.setFailureReason(
                        String.format("price has changed from %s to %s",
                                order.getAuthorizedAmount(), finalAmount)
                );
                orderRepository.save(order);
                log.info("Order {} marked as PRICE_CHANGED_FAILED", order.getId());
                return false;
            }

            log.info("Processing CAPTURE step for order {}", order.getId());
            task.setTaskStep(TaskStep.CAPTURE);
            tasksRepository.save(task);

            var captureRequest = new CapturePaymentRequestDto(
                    finalAmount,
                    order.getCustomerId()
            );

            var captureResponse = paymentStubClient.capture(captureRequest);
            log.info("Capture response for order {}: status={}, captureId={}",
                    order.getId(), captureResponse.status(), captureResponse.captureId());

            if (captureResponse.status() != dev.sorokin.api.payment.CaptureStatus.CAPTURED) {
                log.error("Capture failed for order {}: {}", order.getId(), captureResponse.message());
                handleRetryableFailure(task, "Capture failed: " + captureResponse.message());
                return false;
            }

            order.setCapturedAmount(captureResponse.capturedAmount());
            order.setPaymentStatus(PaymentStatus.SUCCEED_PAID);
            orderRepository.save(order);
            log.info("Capture successful for order {}, amount={}",
                    order.getId(), captureResponse.capturedAmount());

            return true;

        } catch (Exception e) {
            log.error("Error processing task {} for order {}: {}",
                    task.getId(), order.getId(), e.getMessage(), e);
            throw e;
        }
    }

    private void handleRetryableFailure(PaymentTasksEntity task, String reason) {
        int attempts = (task.getAttempts() == null) ? 0 : task.getAttempts();
        attempts++;
        task.setAttempts(attempts);

        if (attempts >= MAX_ATTEMPTS) {
            task.setTaskStatus(TaskStatus.FAILED_NON_RETRYABLE);
            task.setLockedUntil(null);
            log.warn("Task {} reached max attempts, marking as FAILED_NON_RETRYABLE. reason={}",
                    task.getId(), reason);

            updateOrderOnFinalFailure(task.getOrderId(), reason);
        } else {
            task.setTaskStatus(TaskStatus.FAILED_RETRYABLE);
            long backoffSeconds = 10L * attempts;
            task.setNextAttemptAt(Instant.now().plusSeconds(backoffSeconds));
            task.setLockedUntil(null);
            log.info("Task {} marked FAILED_RETRYABLE, attempts={}, nextAttemptAt={}, reason={}",
                    task.getId(), attempts, task.getNextAttemptAt(), reason);
        }
        tasksRepository.save(task);
    }

    private void updateOrderOnFinalFailure(UUID orderId, String reason) {
        var orderOpt = orderRepository.findById(orderId);
        if (orderOpt.isPresent()) {
            var order = orderOpt.get();
            if (order.getPaymentStatus() == PaymentStatus.NEW) {
                order.setPaymentStatus(PaymentStatus.AUTHORIZATION_FAILED);
                order.setFailureReason("Max retry attempts reached: " + reason);
                orderRepository.save(order);
            }
        }
    }
}