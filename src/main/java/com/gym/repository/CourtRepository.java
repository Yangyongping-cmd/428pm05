package com.gym.repository;

import com.gym.entity.Court;
import com.gym.entity.enums.CourtStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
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
    
    Page<Court> findAll(Pageable pageable);
    Page<Court> findByStatus(CourtStatus status, Pageable pageable);
    Page<Court> findByType(String type, Pageable pageable);
    
    @Query("SELECT c FROM Court c WHERE " +
           "(:name IS NULL OR c.name LIKE %:name%) AND " +
           "(:type IS NULL OR c.type = :type) AND " +
           "(:status IS NULL OR c.status = :status)")
    Page<Court> findByConditions(@Param("name") String name,
                                  @Param("type") String type,
                                  @Param("status") CourtStatus status,
                                  Pageable pageable);
    
    @Query("SELECT c FROM Court c WHERE c.status = 'AVAILABLE'")
    Page<Court> findAvailableCourts(Pageable pageable);
}
