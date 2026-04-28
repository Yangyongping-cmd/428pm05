package com.gym.controller;

import com.gym.annotation.OperationLog;
import com.gym.common.Result;
import com.gym.dto.CourtDTO;
import com.gym.entity.Court;
import com.gym.entity.enums.CourtStatus;
import com.gym.service.CourtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/courts")
public class CourtController {

    @Autowired
    private CourtService courtService;

    @GetMapping
    public Result<Page<Court>> getAllCourts(
            @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {
        Page<Court> courts = courtService.getAllCourts(pageable);
        return Result.success(courts);
    }

    @GetMapping("/list")
    public Result<List<Court>> getAllCourtsList() {
        List<Court> courts = courtService.getAllCourts();
        return Result.success(courts);
    }

    @GetMapping("/available")
    public Result<Page<Court>> getAvailableCourts(
            @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {
        Page<Court> courts = courtService.getAvailableCourts(pageable);
        return Result.success(courts);
    }

    @GetMapping("/available/list")
    public Result<List<Court>> getAvailableCourtsList() {
        List<Court> courts = courtService.getAvailableCourts();
        return Result.success(courts);
    }

    @GetMapping("/types")
    public Result<List<String>> getAllCourtTypes() {
        List<String> types = courtService.getAllCourtTypes();
        return Result.success(types);
    }

    @GetMapping("/type/{type}")
    public Result<Page<Court>> getCourtsByType(
            @PathVariable String type,
            @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {
        Page<Court> courts = courtService.getCourtsByType(type, pageable);
        return Result.success(courts);
    }

    @GetMapping("/search")
    public Result<Page<Court>> searchCourts(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) CourtStatus status,
            @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {
        Page<Court> courts = courtService.searchCourts(name, type, status, pageable);
        return Result.success(courts);
    }

    @GetMapping("/{id}")
    public Result<Court> getCourtById(@PathVariable Long id) {
        Court court = courtService.getCourtById(id);
        return Result.success(court);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    @OperationLog(module = "场地管理", operationType = "创建", description = "创建新场地")
    public Result<Court> createCourt(@Validated @RequestBody CourtDTO courtDTO) {
        Court court = courtService.createCourt(courtDTO);
        return Result.success("创建成功", court);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    @OperationLog(module = "场地管理", operationType = "修改", description = "修改场地信息")
    public Result<Court> updateCourt(@PathVariable Long id, @Validated @RequestBody CourtDTO courtDTO) {
        Court court = courtService.updateCourt(id, courtDTO);
        return Result.success("修改成功", court);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    @OperationLog(module = "场地管理", operationType = "删除", description = "删除场地")
    public Result<Void> deleteCourt(@PathVariable Long id) {
        courtService.deleteCourt(id);
        return Result.success();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}/status")
    @OperationLog(module = "场地管理", operationType = "修改", description = "修改场地状态")
    public Result<Court> updateCourtStatus(@PathVariable Long id, @RequestParam CourtStatus status) {
        Court court = courtService.updateCourtStatus(id, status);
        return Result.success("状态修改成功", court);
    }
}
