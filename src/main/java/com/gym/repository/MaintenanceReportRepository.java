package com.gym.repository;

import com.gym.entity.MaintenanceReport;
import com.gym.entity.enums.MaintenanceStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MaintenanceReportRepository extends JpaRepository<MaintenanceReport, Long> {
    List<MaintenanceReport> findByStatus(MaintenanceStatus status);
    List<MaintenanceReport> findByReporterId(Long reporterId);
    List<MaintenanceReport> findByHandlerId(Long handlerId);
    List<MaintenanceReport> findByEquipmentId(Long equipmentId);
    List<MaintenanceReport> findByCourtId(Long courtId);
    
    Page<MaintenanceReport> findAll(Pageable pageable);
    Page<MaintenanceReport> findByStatus(MaintenanceStatus status, Pageable pageable);
    Page<MaintenanceReport> findByReporterId(Long reporterId, Pageable pageable);
    Page<MaintenanceReport> findByHandlerId(Long handlerId, Pageable pageable);
    Page<MaintenanceReport> findByEquipmentId(Long equipmentId, Pageable pageable);
    Page<MaintenanceReport> findByCourtId(Long courtId, Pageable pageable);
    
    @Query("SELECT m FROM MaintenanceReport m WHERE " +
           "(:reporterId IS NULL OR m.reporter.id = :reporterId) AND " +
           "(:handlerId IS NULL OR m.handler.id = :handlerId) AND " +
           "(:status IS NULL OR m.status = :status) AND " +
           "(:equipmentId IS NULL OR m.equipment.id = :equipmentId) AND " +
           "(:courtId IS NULL OR m.court.id = :courtId)")
    Page<MaintenanceReport> findByConditions(@Param("reporterId") Long reporterId,
                                               @Param("handlerId") Long handlerId,
                                               @Param("status") MaintenanceStatus status,
                                               @Param("equipmentId") Long equipmentId,
                                               @Param("courtId") Long courtId,
                                               Pageable pageable);
}
