package com.gym.repository;

import com.gym.entity.OperationLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OperationLogRepository extends JpaRepository<OperationLog, Long> {
    List<OperationLog> findByUserId(Long userId);
    List<OperationLog> findByModule(String module);
    List<OperationLog> findByIsSuccess(Boolean isSuccess);
    
    @Query("SELECT o FROM OperationLog o WHERE o.createTime >= :startTime AND o.createTime < :endTime")
    List<OperationLog> findByDateRange(@Param("startTime") LocalDateTime startTime,
                                         @Param("endTime") LocalDateTime endTime);
}
