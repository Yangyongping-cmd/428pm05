package com.gym.repository;

import com.gym.entity.EquipmentBorrow;
import com.gym.entity.enums.BorrowStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface EquipmentBorrowRepository extends JpaRepository<EquipmentBorrow, Long> {
    List<EquipmentBorrow> findByUserId(Long userId);
    List<EquipmentBorrow> findByStatus(BorrowStatus status);
    List<EquipmentBorrow> findByUserIdAndStatus(Long userId, BorrowStatus status);
    List<EquipmentBorrow> findByEquipmentId(Long equipmentId);
    
    @Query("SELECT b FROM EquipmentBorrow b WHERE b.borrowTime >= :startTime AND b.borrowTime < :endTime")
    List<EquipmentBorrow> findByDateRange(@Param("startTime") LocalDateTime startTime,
                                             @Param("endTime") LocalDateTime endTime);
    
    @Query("SELECT COUNT(b) FROM EquipmentBorrow b WHERE b.equipment.id = :equipmentId AND b.status = 'BORROWED'")
    Long countBorrowedByEquipmentId(@Param("equipmentId") Long equipmentId);
}
