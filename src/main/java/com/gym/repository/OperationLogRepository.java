package com.gym.repository;

import com.gym.entity.OperationLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
    
    Page<OperationLog> findAll(Pageable pageable);
    Page<OperationLog> findByUserId(Long userId, Pageable pageable);
    Page<OperationLog> findByModule(String module, Pageable pageable);
    Page<OperationLog> findByIsSuccess(Boolean isSuccess, Pageable pageable);
    
    @Query("SELECT o FROM OperationLog o WHERE o.createTime >= :startTime AND o.createTime < :endTime")
    List<OperationLog> findByDateRange(@Param("startTime") LocalDateTime startTime,
                                         @Param("endTime") LocalDateTime endTime);
    
    @Query("SELECT o FROM OperationLog o WHERE o.createTime >= :startTime AND o.createTime < :endTime")
    Page<OperationLog> findByDateRange(@Param("startTime") LocalDateTime startTime,
                                         @Param("endTime") LocalDateTime endTime,
                                         Pageable pageable);
    
    @Query("SELECT o FROM OperationLog o WHERE " +
           "(:userId IS NULL OR o.user.id = :userId) AND " +
           "(:module IS NULL OR o.module LIKE %:module%) AND " +
           "(:isSuccess IS NULL OR o.isSuccess = :isSuccess) AND " +
           "(:startTime IS NULL OR o.createTime >= :startTime) AND " +
           "(:endTime IS NULL OR o.createTime < :endTime)")
    Page<OperationLog> findByConditions(@Param("userId") Long userId,
                                          @Param("module") String module,
                                          @Param("isSuccess") Boolean isSuccess,
                                          @Param("startTime") LocalDateTime startTime,
                                          @Param("endTime") LocalDateTime endTime,
                                          Pageable pageable);
}
