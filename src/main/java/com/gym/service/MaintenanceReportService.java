package com.gym.service;

import com.gym.dto.MaintenanceReportDTO;
import com.gym.entity.Court;
import com.gym.entity.Equipment;
import com.gym.entity.MaintenanceReport;
import com.gym.entity.User;
import com.gym.entity.enums.CourtStatus;
import com.gym.entity.enums.EquipmentStatus;
import com.gym.entity.enums.MaintenanceStatus;
import com.gym.exception.BusinessException;
import com.gym.repository.CourtRepository;
import com.gym.repository.EquipmentRepository;
import com.gym.repository.MaintenanceReportRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class MaintenanceReportService {

    @Autowired
    private MaintenanceReportRepository maintenanceReportRepository;

    @Autowired
    private EquipmentRepository equipmentRepository;

    @Autowired
    private CourtRepository courtRepository;

    public List<MaintenanceReport> getAllReports() {
        return maintenanceReportRepository.findAll();
    }

    public List<MaintenanceReport> getReportsByStatus(MaintenanceStatus status) {
        return maintenanceReportRepository.findByStatus(status);
    }

    public List<MaintenanceReport> getReportsByReporter(Long reporterId) {
        return maintenanceReportRepository.findByReporterId(reporterId);
    }

    public List<MaintenanceReport> getMyReports(User user) {
        return maintenanceReportRepository.findByReporterId(user.getId());
    }

    public MaintenanceReport getReportById(Long id) {
        return maintenanceReportRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "报修记录不存在"));
    }

    @Transactional
    public MaintenanceReport createReport(User reporter, MaintenanceReportDTO reportDTO) {
        MaintenanceReport report = new MaintenanceReport();
        report.setReporter(reporter);
        report.setTitle(reportDTO.getTitle());
        report.setDescription(reportDTO.getDescription());
        report.setDamageLevel(reportDTO.getDamageLevel());
        report.setStatus(MaintenanceStatus.PENDING);

        if (reportDTO.getEquipmentId() != null) {
            Equipment equipment = equipmentRepository.findById(reportDTO.getEquipmentId())
                    .orElseThrow(() -> new BusinessException(404, "器材不存在"));
            report.setEquipment(equipment);
            equipment.setStatus(EquipmentStatus.UNDER_MAINTENANCE);
            equipmentRepository.save(equipment);
        }

        if (reportDTO.getCourtId() != null) {
            Court court = courtRepository.findById(reportDTO.getCourtId())
                    .orElseThrow(() -> new BusinessException(404, "场地不存在"));
            report.setCourt(court);
            court.setStatus(CourtStatus.MAINTENANCE);
            courtRepository.save(court);
        }

        if (reportDTO.getEquipmentId() == null && reportDTO.getCourtId() == null) {
            throw new BusinessException(400, "必须指定报修的器材或场地");
        }

        return maintenanceReportRepository.save(report);
    }

    @Transactional
    public MaintenanceReport startHandle(Long reportId, User handler) {
        MaintenanceReport report = maintenanceReportRepository.findById(reportId)
                .orElseThrow(() -> new BusinessException(404, "报修记录不存在"));

        if (report.getStatus() != MaintenanceStatus.PENDING) {
            throw new BusinessException(400, "该报修已在处理中或已完成");
        }

        report.setStatus(MaintenanceStatus.IN_PROGRESS);
        report.setHandler(handler);
        report.setHandleTime(LocalDateTime.now());

        return maintenanceReportRepository.save(report);
    }

    @Transactional
    public MaintenanceReport resolveReport(Long reportId, String handlingDescription) {
        MaintenanceReport report = maintenanceReportRepository.findById(reportId)
                .orElseThrow(() -> new BusinessException(404, "报修记录不存在"));

        if (report.getStatus() != MaintenanceStatus.IN_PROGRESS) {
            throw new BusinessException(400, "该报修尚未开始处理");
        }

        report.setStatus(MaintenanceStatus.RESOLVED);
        report.setHandlingDescription(handlingDescription);
        report.setCompleteTime(LocalDateTime.now());

        if (report.getEquipment() != null) {
            Equipment equipment = report.getEquipment();
            if (equipment.getAvailableQuantity() > 0) {
                equipment.setStatus(EquipmentStatus.AVAILABLE);
            } else if (equipment.getBorrowedQuantity() > 0) {
                equipment.setStatus(EquipmentStatus.BORROWED);
            } else {
                equipment.setStatus(EquipmentStatus.DAMAGED);
            }
            equipmentRepository.save(equipment);
        }

        if (report.getCourt() != null) {
            Court court = report.getCourt();
            court.setStatus(CourtStatus.AVAILABLE);
            courtRepository.save(court);
        }

        return maintenanceReportRepository.save(report);
    }

    @Transactional
    public MaintenanceReport cancelReport(Long reportId, User user) {
        MaintenanceReport report = maintenanceReportRepository.findById(reportId)
                .orElseThrow(() -> new BusinessException(404, "报修记录不存在"));

        if (!user.getRole().name().equals("ADMIN") && !report.getReporter().getId().equals(user.getId())) {
            throw new BusinessException(403, "无权限取消该报修");
        }

        if (report.getStatus() == MaintenanceStatus.RESOLVED || report.getStatus() == MaintenanceStatus.CANCELLED) {
            throw new BusinessException(400, "该报修已完成或已取消");
        }

        report.setStatus(MaintenanceStatus.CANCELLED);
        report.setCompleteTime(LocalDateTime.now());

        if (report.getEquipment() != null) {
            Equipment equipment = report.getEquipment();
            if (equipment.getAvailableQuantity() > 0) {
                equipment.setStatus(EquipmentStatus.AVAILABLE);
            } else if (equipment.getBorrowedQuantity() > 0) {
                equipment.setStatus(EquipmentStatus.BORROWED);
            }
            equipmentRepository.save(equipment);
        }

        if (report.getCourt() != null) {
            Court court = report.getCourt();
            court.setStatus(CourtStatus.AVAILABLE);
            courtRepository.save(court);
        }

        return maintenanceReportRepository.save(report);
    }
}
