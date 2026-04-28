package com.gym.controller;

import com.gym.common.Result;
import com.gym.entity.OperationLog;
import com.gym.service.OperationLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/logs")
@PreAuthorize("hasRole('ADMIN')")
public class OperationLogController {

    @Autowired
    private OperationLogService operationLogService;

    @GetMapping
    public Result<Page<OperationLog>> getOperationLogs(
            @PageableDefault(size = 10, sort = "createTime", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<OperationLog> logs = operationLogService.getOperationLogs(pageable);
        return Result.success(logs);
    }

    @GetMapping("/{id}")
    public Result<OperationLog> getOperationLogById(@PathVariable Long id) {
        OperationLog log = operationLogService.getOperationLogById(id);
        return Result.success(log);
    }

    @GetMapping("/user/{userId}")
    public Result<Page<OperationLog>> getOperationLogsByUserId(
            @PathVariable Long userId,
            @PageableDefault(size = 10, sort = "createTime", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<OperationLog> logs = operationLogService.getOperationLogsByUserId(userId, pageable);
        return Result.success(logs);
    }

    @GetMapping("/module/{module}")
    public Result<Page<OperationLog>> getOperationLogsByModule(
            @PathVariable String module,
            @PageableDefault(size = 10, sort = "createTime", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<OperationLog> logs = operationLogService.getOperationLogsByModule(module, pageable);
        return Result.success(logs);
    }

    @GetMapping("/status/{isSuccess}")
    public Result<Page<OperationLog>> getOperationLogsByStatus(
            @PathVariable Boolean isSuccess,
            @PageableDefault(size = 10, sort = "createTime", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<OperationLog> logs = operationLogService.getOperationLogsByStatus(isSuccess, pageable);
        return Result.success(logs);
    }

    @GetMapping("/search")
    public Result<Page<OperationLog>> searchOperationLogs(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String module,
            @RequestParam(required = false) Boolean isSuccess,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime,
            @PageableDefault(size = 10, sort = "createTime", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<OperationLog> logs = operationLogService.searchOperationLogs(
                userId, module, isSuccess, startTime, endTime, pageable);
        return Result.success(logs);
    }

    @GetMapping("/recent/{limit}")
    public Result<List<OperationLog>> getRecentOperationLogs(@PathVariable int limit) {
        if (limit > 100) {
            limit = 100;
        }
        List<OperationLog> logs = operationLogService.getRecentOperationLogs(limit);
        return Result.success(logs);
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteOperationLog(@PathVariable Long id) {
        operationLogService.deleteOperationLog(id);
        return Result.success();
    }

    @DeleteMapping("/clean")
    public Result<Void> cleanOperationLogs(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        operationLogService.deleteOperationLogsByDateRange(startTime, endTime);
        return Result.success();
    }
}
