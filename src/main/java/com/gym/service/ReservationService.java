package com.gym.service;

import com.gym.dto.ReservationDTO;
import com.gym.entity.Court;
import com.gym.entity.Reservation;
import com.gym.entity.User;
import com.gym.entity.enums.CourtStatus;
import com.gym.entity.enums.ReservationStatus;
import com.gym.exception.BusinessException;
import com.gym.repository.CourtRepository;
import com.gym.repository.ReservationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReservationService {

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private CourtRepository courtRepository;

    public List<Reservation> getAllReservations() {
        return reservationRepository.findAll();
    }

    public Page<Reservation> getAllReservations(Pageable pageable) {
        return reservationRepository.findAll(pageable);
    }

    public List<Reservation> getReservationsByUser(Long userId) {
        return reservationRepository.findByUserId(userId);
    }

    public Page<Reservation> getReservationsByUser(Long userId, Pageable pageable) {
        return reservationRepository.findByUserId(userId, pageable);
    }

    public List<Reservation> getReservationsByCourt(Long courtId) {
        return reservationRepository.findByCourtId(courtId);
    }

    public Page<Reservation> getReservationsByCourt(Long courtId, Pageable pageable) {
        return reservationRepository.findByCourtId(courtId, pageable);
    }

    public Reservation getReservationById(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "预约记录不存在"));
    }

    public Reservation getReservationByIdAndUser(Long id, Long userId) {
        return reservationRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new BusinessException(404, "预约记录不存在或无权限访问"));
    }

    public Page<Reservation> searchReservations(Long userId, Long courtId, ReservationStatus status, 
                                                 LocalDateTime startTime, LocalDateTime endTime, Pageable pageable) {
        return reservationRepository.findByConditions(userId, courtId, status, startTime, endTime, pageable);
    }

    @Transactional
    public Reservation createReservation(User user, ReservationDTO reservationDTO) {
        Court court = courtRepository.findById(reservationDTO.getCourtId())
                .orElseThrow(() -> new BusinessException(404, "场地不存在"));

        if (court.getStatus() != CourtStatus.AVAILABLE) {
            throw new BusinessException(400, "该场地当前不可预约");
        }

        LocalDateTime startTime = reservationDTO.getStartTime();
        LocalDateTime endTime = reservationDTO.getEndTime();

        validateReservationTime(startTime, endTime);

        List<Reservation> conflicts = reservationRepository.findConflictingReservations(
                court.getId(), startTime, endTime
        );

        if (!conflicts.isEmpty()) {
            throw new BusinessException(400, "该时段已被预约，请选择其他时段");
        }

        Reservation reservation = new Reservation();
        reservation.setUser(user);
        reservation.setCourt(court);
        reservation.setStartTime(startTime);
        reservation.setEndTime(endTime);
        reservation.setRemark(reservationDTO.getRemark());
        reservation.setStatus(ReservationStatus.RESERVED);

        return reservationRepository.save(reservation);
    }

    @Transactional
    public Reservation cancelReservation(Long reservationId, User user) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new BusinessException(404, "预约记录不存在"));

        if (!user.getRole().name().equals("ADMIN") && !reservation.getUser().getId().equals(user.getId())) {
            throw new BusinessException(403, "无权限取消该预约");
        }

        if (reservation.getStatus() != ReservationStatus.RESERVED) {
            throw new BusinessException(400, "该预约已取消或已完成");
        }

        if (reservation.getStartTime().isBefore(LocalDateTime.now())) {
            throw new BusinessException(400, "预约时间已过，无法取消");
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        return reservationRepository.save(reservation);
    }

    @Transactional
    public void deleteReservation(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "预约记录不存在"));
        reservationRepository.delete(reservation);
    }

    public List<Reservation> getReservationsByDateRange(LocalDateTime startTime, LocalDateTime endTime) {
        return reservationRepository.findByDateRange(startTime, endTime);
    }

    public Page<Reservation> getReservationsByDateRange(LocalDateTime startTime, LocalDateTime endTime, Pageable pageable) {
        return reservationRepository.findByDateRange(startTime, endTime, pageable);
    }

    public boolean checkAvailability(Long courtId, LocalDateTime startTime, LocalDateTime endTime) {
        validateReservationTime(startTime, endTime);
        
        List<Reservation> conflicts = reservationRepository.findConflictingReservations(
                courtId, startTime, endTime
        );
        
        return conflicts.isEmpty();
    }

    private void validateReservationTime(LocalDateTime startTime, LocalDateTime endTime) {
        if (startTime == null || endTime == null) {
            throw new BusinessException(400, "预约时间不能为空");
        }

        if (startTime.isBefore(LocalDateTime.now())) {
            throw new BusinessException(400, "预约时间不能早于当前时间");
        }

        if (endTime.isBefore(startTime)) {
            throw new BusinessException(400, "结束时间不能早于开始时间");
        }

        if (startTime.isEqual(endTime)) {
            throw new BusinessException(400, "开始时间和结束时间不能相同");
        }

        long minutes = java.time.Duration.between(startTime, endTime).toMinutes();
        if (minutes < 30) {
            throw new BusinessException(400, "预约时长至少需要30分钟");
        }
    }
}
