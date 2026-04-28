package com.gym.repository;

import com.gym.entity.MaintenanceReport;
import com.gym.entity.enums.MaintenanceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MaintenanceReportRepository extends JpaRepository<MaintenanceReport, Long> {
    List<MaintenanceReport> findByStatus(MaintenanceStatus status);
    List<MaintenanceReport> findByReporterId(Long reporterId);
    List<MaintenanceReport> findByHandlerId(Long handlerId);
    List<MaintenanceReport> findByEquipmentId(Long equipmentId);
    List<MaintenanceReport> findByCourtId(Long courtId);
}
