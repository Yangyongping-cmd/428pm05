package com.gym.controller;

import com.gym.annotation.OperationLog;
import com.gym.common.Result;
import com.gym.dto.MaintenanceReportDTO;
import com.gym.entity.MaintenanceReport;
import com.gym.entity.User;
import com.gym.entity.enums.MaintenanceStatus;
import com.gym.service.MaintenanceReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/maintenance")
public class MaintenanceReportController {

    @Autowired
    private MaintenanceReportService maintenanceReportService;

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public Result<List<MaintenanceReport>> getAllReports() {
        List<MaintenanceReport> reports = maintenanceReportService.getAllReports();
        return Result.success(reports);
    }

    @GetMapping("/my")
    public Result<List<MaintenanceReport>> getMyReports() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof User) {
            User user = (User) authentication.getPrincipal();
            List<MaintenanceReport> reports = maintenanceReportService.getMyReports(user);
            return Result.success(reports);
        }
        return Result.error(401, "未登录");
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<List<MaintenanceReport>> getReportsByStatus(@PathVariable MaintenanceStatus status) {
        List<MaintenanceReport> reports = maintenanceReportService.getReportsByStatus(status);
        return Result.success(reports);
    }

    @GetMapping("/{id}")
    public Result<MaintenanceReport> getReportById(@PathVariable Long id) {
        MaintenanceReport report = maintenanceReportService.getReportById(id);
        return Result.success(report);
    }

    @PostMapping
    @OperationLog(module = "故障报修", operationType = "创建", description = "用户提交故障报修")
    public Result<MaintenanceReport> createReport(@Validated @RequestBody MaintenanceReportDTO reportDTO) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof User) {
            User user = (User) authentication.getPrincipal();
            MaintenanceReport report = maintenanceReportService.createReport(user, reportDTO);
            return Result.success("报修成功", report);
        }
        return Result.error(401, "未登录");
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/{id}/start")
    @OperationLog(module = "故障报修", operationType = "处理", description = "管理员开始处理报修")
    public Result<MaintenanceReport> startHandle(@PathVariable Long id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof User) {
            User user = (User) authentication.getPrincipal();
            MaintenanceReport report = maintenanceReportService.startHandle(id, user);
            return Result.success("已开始处理", report);
        }
        return Result.error(401, "未登录");
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/{id}/resolve")
    @OperationLog(module = "故障报修", operationType = "处理", description = "管理员完成报修处理")
    public Result<MaintenanceReport> resolveReport(
            @PathVariable Long id,
            @RequestParam(required = false) String handlingDescription) {
        MaintenanceReport report = maintenanceReportService.resolveReport(id, handlingDescription);
        return Result.success("处理完成", report);
    }

    @PostMapping("/{id}/cancel")
    @OperationLog(module = "故障报修", operationType = "取消", description = "用户取消报修")
    public Result<MaintenanceReport> cancelReport(@PathVariable Long id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof User) {
            User user = (User) authentication.getPrincipal();
            MaintenanceReport report = maintenanceReportService.cancelReport(id, user);
            return Result.success("已取消", report);
        }
        return Result.error(401, "未登录");
    }
}
