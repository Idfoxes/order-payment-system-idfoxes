package dev.sorokin.domain;

import dev.sorokin.api.OrderCreateRequestDto;
import dev.sorokin.domain.enums.PaymentStatus;
import dev.sorokin.domain.enums.TaskStatus;
import dev.sorokin.domain.enums.TaskStep;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderJpaRepository orderRepository;
    private final PaymentTasksRepository tasksRepository;

    public OrderEntity createOrder(OrderCreateRequestDto requestDto) {
        var entity = OrderEntity.builder()
                .address(requestDto.address())
                .clientEstimate(requestDto.clientEstimate())
                .customerId(requestDto.customerId())
                .paymentStatus(PaymentStatus.NEW)
                .build();

        entity = orderRepository.save(entity);

        var task = PaymentTasksEntity.builder()
                .orderId(entity.getId())
                .taskStatus(TaskStatus.NEW)
                .taskStep(TaskStep.AUTH)
                .attempts(0)
                .build();
        tasksRepository.save(task);

        log.info("Created order with id {} and payment task", entity.getId());
        return entity;
    }

    public Optional<OrderEntity> findOrder(UUID id) {
        return orderRepository.findById(id);
    }
}