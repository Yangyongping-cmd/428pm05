package com.gym.controller;

import com.gym.annotation.OperationLog;
import com.gym.common.Result;
import com.gym.dto.EquipmentBorrowDTO;
import com.gym.entity.EquipmentBorrow;
import com.gym.entity.User;
import com.gym.entity.enums.BorrowStatus;
import com.gym.service.EquipmentBorrowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/borrows")
public class EquipmentBorrowController {

    @Autowired
    private EquipmentBorrowService borrowService;

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public Result<List<EquipmentBorrow>> getAllBorrows() {
        List<EquipmentBorrow> borrows = borrowService.getAllBorrows();
        return Result.success(borrows);
    }

    @GetMapping("/my")
    public Result<List<EquipmentBorrow>> getMyBorrows() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof User) {
            User user = (User) authentication.getPrincipal();
            List<EquipmentBorrow> borrows = borrowService.getMyBorrows(user);
            return Result.success(borrows);
        }
        return Result.error(401, "未登录");
    }

    @GetMapping("/my/active")
    public Result<List<EquipmentBorrow>> getMyActiveBorrows() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof User) {
            User user = (User) authentication.getPrincipal();
            List<EquipmentBorrow> borrows = borrowService.getMyActiveBorrows(user);
            return Result.success(borrows);
        }
        return Result.error(401, "未登录");
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<List<EquipmentBorrow>> getBorrowsByStatus(@PathVariable BorrowStatus status) {
        List<EquipmentBorrow> borrows = borrowService.getBorrowsByStatus(status);
        return Result.success(borrows);
    }

    @GetMapping("/equipment/{equipmentId}")
    public Result<List<EquipmentBorrow>> getBorrowsByEquipment(@PathVariable Long equipmentId) {
        List<EquipmentBorrow> borrows = borrowService.getBorrowsByEquipment(equipmentId);
        return Result.success(borrows);
    }

    @GetMapping("/{id}")
    public Result<EquipmentBorrow> getBorrowById(@PathVariable Long id) {
        EquipmentBorrow borrow = borrowService.getBorrowById(id);
        return Result.success(borrow);
    }

    @PostMapping
    @OperationLog(module = "器材借用", operationType = "借用", description = "用户借用器材")
    public Result<EquipmentBorrow> borrowEquipment(@Validated @RequestBody EquipmentBorrowDTO borrowDTO) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof User) {
            User user = (User) authentication.getPrincipal();
            EquipmentBorrow borrow = borrowService.borrowEquipment(user, borrowDTO);
            return Result.success("借用成功", borrow);
        }
        return Result.error(401, "未登录");
    }

    @PostMapping("/{id}/return")
    @OperationLog(module = "器材借用", operationType = "归还", description = "用户归还器材")
    public Result<EquipmentBorrow> returnEquipment(
            @PathVariable Long id,
            @RequestParam(required = false) String returnRemark) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof User) {
            User user = (User) authentication.getPrincipal();
            EquipmentBorrow borrow = borrowService.userReturnEquipment(user, id, returnRemark);
            return Result.success("归还成功", borrow);
        }
        return Result.error(401, "未登录");
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/{id}/return/admin")
    @OperationLog(module = "器材借用", operationType = "归还", description = "管理员处理归还")
    public Result<EquipmentBorrow> returnEquipmentByAdmin(
            @PathVariable Long id,
            @RequestParam(required = false) String returnRemark,
            @RequestParam(defaultValue = "false") boolean isDamaged) {
        EquipmentBorrow borrow = borrowService.returnEquipment(id, returnRemark, isDamaged);
        return Result.success("处理成功", borrow);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/date-range")
    public Result<List<EquipmentBorrow>> getBorrowsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        List<EquipmentBorrow> borrows = borrowService.getBorrowsByDateRange(startTime, endTime);
        return Result.success(borrows);
    }
}
