package dev.sorokin.domain.order;

import dev.sorokin.domain.task.TaskService;
import dev.sorokin.dto.OrderCreateRequestDto;
import dev.sorokin.domain.enums.PaymentStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderJpaRepository orderRepository;
    private final TaskService taskService;

    @Transactional
    public OrderEntity createOrder(OrderCreateRequestDto requestDto) {
        validateOrderRequest(requestDto);

        var entity = OrderEntity.builder()
                .address(requestDto.address())
                .clientEstimate(requestDto.clientEstimate())
                .customerId(requestDto.customerId())
                .paymentStatus(PaymentStatus.NEW)
                .build();

        entity = orderRepository.save(entity);
        taskService.createPaymentTask(entity.getId());

        log.info("Created order with id {} and payment task", entity.getId());
        return entity;
    }

    private void validateOrderRequest(OrderCreateRequestDto request) {
        if (request.clientEstimate().compareTo(new BigDecimal("1000000")) > 0) {
            throw new IllegalArgumentException("Client estimate cannot exceed 1,000,000");
        }
    }

    public Optional<OrderEntity> findOrder(UUID id) {
        return orderRepository.findById(id);
    }
}