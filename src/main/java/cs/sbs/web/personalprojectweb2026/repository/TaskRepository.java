package cs.sbs.web.personalprojectweb2026.repository;

import cs.sbs.web.personalprojectweb2026.domain.entity.Task;
import cs.sbs.web.personalprojectweb2026.domain.enums.TaskPriority;
import cs.sbs.web.personalprojectweb2026.domain.enums.TaskStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TaskRepository extends JpaRepository<Task, Long> {

    Optional<Task> findByIdAndUserIdAndDeletedFalse(Long id, Long userId);

    Page<Task> findByUserIdAndDeletedFalse(Long userId, Pageable pageable);

    @Query("""
            SELECT t FROM Task t WHERE t.userId = :userId AND t.deleted = false
            AND (:keyword IS NULL OR LOWER(t.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
                 OR LOWER(t.description) LIKE LOWER(CONCAT('%', :keyword, '%')))
            AND (:status IS NULL OR t.status = :status)
            AND (:categoryId IS NULL OR t.categoryId = :categoryId)
            AND (:parentOnly IS NULL OR (:parentOnly = true AND t.parentId IS NULL) OR (:parentOnly = false))
            """)
    Page<Task> search(@Param("userId") Long userId,
                      @Param("keyword") String keyword,
                      @Param("status") TaskStatus status,
                      @Param("categoryId") Long categoryId,
                      @Param("parentOnly") Boolean parentOnly,
                      Pageable pageable);

    List<Task> findByUserIdAndParentIdAndDeletedFalse(Long userId, Long parentId);

    long countByUserIdAndParentIdAndDeletedFalse(Long userId, Long parentId);

    long countByUserIdAndStatusAndDeletedFalse(Long userId, TaskStatus status);

    long countByUserIdAndPriorityAndDeletedFalse(Long userId, TaskPriority priority);

    @Query("""
            SELECT COUNT(t) FROM Task t WHERE t.userId = :userId AND t.deleted = false
            AND t.dueDate < :today AND t.status <> :doneStatus
            """)
    long countOverdue(@Param("userId") Long userId, @Param("today") LocalDate today,
                      @Param("doneStatus") TaskStatus doneStatus);

    @Query("""
            SELECT COUNT(t) FROM Task t WHERE t.userId = :userId AND t.deleted = false
            AND t.dueDate >= :today AND t.dueDate <= :until AND t.status <> :doneStatus
            """)
    long countDueSoon(@Param("userId") Long userId, @Param("today") LocalDate today,
                      @Param("until") LocalDate until, @Param("doneStatus") TaskStatus doneStatus);

    @Query("SELECT COUNT(t) FROM Task t WHERE t.userId = :userId AND t.deleted = false AND t.updatedAt >= :since")
    long countUpdatedSince(@Param("userId") Long userId, @Param("since") Instant since);
}
