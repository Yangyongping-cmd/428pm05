package com.gym.repository;

import com.gym.entity.Court;
import com.gym.entity.enums.CourtStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CourtRepository extends JpaRepository<Court, Long> {
    List<Court> findByStatus(CourtStatus status);
    List<Court> findByType(String type);
    
    @Query("SELECT c FROM Court c WHERE c.status = 'AVAILABLE'")
    List<Court> findAvailableCourts();
    
    @Query("SELECT DISTINCT c.type FROM Court c")
    List<String> findAllTypes();
    
    Optional<Court> findByIdAndStatus(Long id, CourtStatus status);
}
