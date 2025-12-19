package dev.sorokin.domain.task;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface PaymentTasksRepository extends JpaRepository<PaymentTasksEntity, UUID> {
    @Query(value = """
            SELECT * FROM payment_tasks
            WHERE
              (task_status = :newStatus)
              OR (task_status = :failedRetryStatus AND next_attempt_at <= :now)
            ORDER BY created_at
            LIMIT :batchSize
            FOR UPDATE SKIP LOCKED
            """, nativeQuery = true)
    List<PaymentTasksEntity> findReadyForProcessing(
            @Param("newStatus") String newStatus,
            @Param("failedRetryStatus") String failedRetryStatus,
            @Param("batchSize") int batchSize,
            @Param("now") Instant now
    );
}