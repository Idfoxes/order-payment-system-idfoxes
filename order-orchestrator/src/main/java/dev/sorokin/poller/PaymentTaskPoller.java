package dev.sorokin.poller;

import dev.sorokin.domain.service.DispatcherService;
import dev.sorokin.domain.task.PaymentTasksEntity;
import dev.sorokin.domain.task.PaymentTasksRepository;
import dev.sorokin.domain.enums.TaskStatus;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Component
@Slf4j
@RequiredArgsConstructor
public class PaymentTaskPoller {
    private final PaymentTasksRepository tasksRepository;
    private final DispatcherService dispatcherService;

    private static final int DEFAULT_BATCH_SIZE = 10;
    private static final Duration LOCK_TTL = Duration.ofSeconds(30);

    @Scheduled(fixedDelayString = "5s")
    @Transactional
    public void poll() {
        log.info("Polling for tasks...");

        var now = Instant.now();
        List<PaymentTasksEntity> tasks = tasksRepository.findReadyForProcessing(
                TaskStatus.NEW.name(),
                TaskStatus.FAILED_RETRYABLE.name(),
                DEFAULT_BATCH_SIZE,
                now
        );

        if (tasks.isEmpty()) {
            return;
        }

        log.info("Poller picked tasks: {} ", tasks.size());

        for (var task : tasks) {
            task.setTaskStatus(TaskStatus.IN_PROGRESS);
            task.setLockedUntil(now.plus(LOCK_TTL));
            tasksRepository.save(task);

            CompletableFuture.runAsync(() -> {
                try {
                    dispatcherService.processTask(task);
                } catch (Exception e) {
                    log.error("Error processing task: {}", task.getId(), e);
                }
            });
        }
    }
}