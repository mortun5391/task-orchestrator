package com.example.taskorchestrator.domain;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TaskRepository extends JpaRepository<TaskEntity, UUID> {

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = """
            UPDATE tasks
            SET status = 'PROCESSING',
                started_at = NOW(),
                worker_id = :workerId,
                updated_at = NOW()
            WHERE id IN (
                SELECT id
                FROM tasks
                WHERE status = 'PENDING'
                  AND (next_run_at IS NULL OR next_run_at <= NOW())
                ORDER BY CASE priority
                    WHEN 'HIGH' THEN 3
                    WHEN 'MEDIUM' THEN 2
                    WHEN 'LOW' THEN 1
                    ELSE 0
                END DESC, created_at
                LIMIT :limit
                FOR UPDATE SKIP LOCKED
            )
            """, nativeQuery = true)
    int claimNextBatch(@Param("workerId") String workerId, @Param("limit") int limit);

    List<TaskEntity> findByWorkerIdAndStatus(String workerId, TaskStatus status);

    @Query("""
            SELECT t FROM TaskEntity t
            WHERE (:status IS NULL OR t.status = :status)
              AND (:type IS NULL OR t.type = :type)
              AND (:priority IS NULL OR t.priority = :priority)
            """)
    Page<TaskEntity> findFiltered(@Param("status") TaskStatus status,
                                  @Param("type") String type,
                                  @Param("priority") TaskPriority priority,
                                  Pageable pageable);

    Optional<TaskEntity> findById(UUID id);
}
