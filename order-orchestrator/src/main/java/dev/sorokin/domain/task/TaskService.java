package dev.sorokin.domain.task;

import dev.sorokin.domain.enums.TaskStatus;
import dev.sorokin.domain.enums.TaskStep;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class TaskService {

    private final PaymentTasksRepository paymentTasksRepository;

    @Transactional
    public PaymentTasksEntity createPaymentTask(UUID orderId) {
        var task = PaymentTasksEntity.builder()
                .orderId(orderId)
                .taskStatus(TaskStatus.NEW)
                .taskStep(TaskStep.AUTH)
                .attempts(0)
                .build();

        var savedTask = paymentTasksRepository.save(task);
        log.info("Created payment task id={} for order id={}", savedTask.getId(), orderId);
        return savedTask;
    }
}