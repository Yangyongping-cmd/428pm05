package com.gym.controller;

import com.gym.annotation.OperationLog;
import com.gym.common.Result;
import com.gym.dto.ReservationDTO;
import com.gym.entity.Reservation;
import com.gym.entity.User;
import com.gym.service.ReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    @Autowired
    private ReservationService reservationService;

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public Result<List<Reservation>> getAllReservations() {
        List<Reservation> reservations = reservationService.getAllReservations();
        return Result.success(reservations);
    }

    @GetMapping("/my")
    public Result<List<Reservation>> getMyReservations() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof User) {
            User user = (User) authentication.getPrincipal();
            List<Reservation> reservations = reservationService.getReservationsByUser(user.getId());
            return Result.success(reservations);
        }
        return Result.error(401, "未登录");
    }

    @GetMapping("/court/{courtId}")
    public Result<List<Reservation>> getReservationsByCourt(@PathVariable Long courtId) {
        List<Reservation> reservations = reservationService.getReservationsByCourt(courtId);
        return Result.success(reservations);
    }

    @GetMapping("/{id}")
    public Result<Reservation> getReservationById(@PathVariable Long id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof User) {
            User user = (User) authentication.getPrincipal();
            Reservation reservation;
            if (user.getRole().name().equals("ADMIN")) {
                reservation = reservationService.getReservationById(id);
            } else {
                reservation = reservationService.getReservationByIdAndUser(id, user.getId());
            }
            return Result.success(reservation);
        }
        return Result.error(401, "未登录");
    }

    @PostMapping
    @OperationLog(module = "预约管理", operationType = "创建", description = "用户预约场地")
    public Result<Reservation> createReservation(@Validated @RequestBody ReservationDTO reservationDTO) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof User) {
            User user = (User) authentication.getPrincipal();
            Reservation reservation = reservationService.createReservation(user, reservationDTO);
            return Result.success("预约成功", reservation);
        }
        return Result.error(401, "未登录");
    }

    @PostMapping("/{id}/cancel")
    @OperationLog(module = "预约管理", operationType = "取消", description = "用户取消预约")
    public Result<Reservation> cancelReservation(@PathVariable Long id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof User) {
            User user = (User) authentication.getPrincipal();
            Reservation reservation = reservationService.cancelReservation(id, user);
            return Result.success("取消成功", reservation);
        }
        return Result.error(401, "未登录");
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    @OperationLog(module = "预约管理", operationType = "删除", description = "管理员删除预约")
    public Result<Void> deleteReservation(@PathVariable Long id) {
        reservationService.deleteReservation(id);
        return Result.success();
    }

    @GetMapping("/check-availability")
    public Result<Map<String, Object>> checkAvailability(
            @RequestParam Long courtId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        
        boolean available = reservationService.checkAvailability(courtId, startTime, endTime);
        
        Map<String, Object> result = new HashMap<>();
        result.put("courtId", courtId);
        result.put("startTime", startTime);
        result.put("endTime", endTime);
        result.put("available", available);
        
        return Result.success(result);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/date-range")
    public Result<List<Reservation>> getReservationsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        List<Reservation> reservations = reservationService.getReservationsByDateRange(startTime, endTime);
        return Result.success(reservations);
    }
}
