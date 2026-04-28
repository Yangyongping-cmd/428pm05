package com.gym.repository;

import com.gym.entity.Reservation;
import com.gym.entity.enums.ReservationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByUserId(Long userId);
    List<Reservation> findByCourtId(Long courtId);
    List<Reservation> findByStatus(ReservationStatus status);
    List<Reservation> findByUserIdAndStatus(Long userId, ReservationStatus status);
    
    @Query("SELECT r FROM Reservation r WHERE r.court.id = :courtId AND r.status = 'RESERVED' AND " +
           "((r.startTime < :endTime AND r.endTime > :startTime))")
    List<Reservation> findConflictingReservations(@Param("courtId") Long courtId,
                                                    @Param("startTime") LocalDateTime startTime,
                                                    @Param("endTime") LocalDateTime endTime);
    
    @Query("SELECT r FROM Reservation r WHERE r.court.id = :courtId AND r.id != :excludeId AND " +
           "r.status = 'RESERVED' AND ((r.startTime < :endTime AND r.endTime > :startTime))")
    List<Reservation> findConflictingReservationsExcluding(@Param("courtId") Long courtId,
                                                              @Param("startTime") LocalDateTime startTime,
                                                              @Param("endTime") LocalDateTime endTime,
                                                              @Param("excludeId") Long excludeId);
    
    Optional<Reservation> findByIdAndUserId(Long id, Long userId);
    
    @Query("SELECT r FROM Reservation r WHERE r.startTime >= :startTime AND r.startTime < :endTime")
    List<Reservation> findByDateRange(@Param("startTime") LocalDateTime startTime,
                                        @Param("endTime") LocalDateTime endTime);
    
    Page<Reservation> findAll(Pageable pageable);
    Page<Reservation> findByUserId(Long userId, Pageable pageable);
    Page<Reservation> findByCourtId(Long courtId, Pageable pageable);
    Page<Reservation> findByStatus(ReservationStatus status, Pageable pageable);
    Page<Reservation> findByUserIdAndStatus(Long userId, ReservationStatus status, Pageable pageable);
    
    @Query("SELECT r FROM Reservation r WHERE " +
           "(:userId IS NULL OR r.user.id = :userId) AND " +
           "(:courtId IS NULL OR r.court.id = :courtId) AND " +
           "(:status IS NULL OR r.status = :status) AND " +
           "(:startTime IS NULL OR r.startTime >= :startTime) AND " +
           "(:endTime IS NULL OR r.startTime < :endTime)")
    Page<Reservation> findByConditions(@Param("userId") Long userId,
                                         @Param("courtId") Long courtId,
                                         @Param("status") ReservationStatus status,
                                         @Param("startTime") LocalDateTime startTime,
                                         @Param("endTime") LocalDateTime endTime,
                                         Pageable pageable);
    
    @Query("SELECT r FROM Reservation r WHERE r.startTime >= :startTime AND r.startTime < :endTime")
    Page<Reservation> findByDateRange(@Param("startTime") LocalDateTime startTime,
                                        @Param("endTime") LocalDateTime endTime,
                                        Pageable pageable);
}
