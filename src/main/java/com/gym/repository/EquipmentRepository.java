package com.gym.repository;

import com.gym.entity.Equipment;
import com.gym.entity.enums.EquipmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface EquipmentRepository extends JpaRepository<Equipment, Long> {
    List<Equipment> findByStatus(EquipmentStatus status);
    List<Equipment> findByCategory(String category);
    
    @Query("SELECT DISTINCT e.category FROM Equipment e")
    List<String> findAllCategories();
    
    @Query("SELECT e FROM Equipment e WHERE e.availableQuantity > 0")
    List<Equipment> findAvailableEquipment();
    
    Page<Equipment> findAll(Pageable pageable);
    Page<Equipment> findByStatus(EquipmentStatus status, Pageable pageable);
    Page<Equipment> findByCategory(String category, Pageable pageable);
    
    @Query("SELECT e FROM Equipment e WHERE " +
           "(:name IS NULL OR e.name LIKE %:name%) AND " +
           "(:category IS NULL OR e.category = :category) AND " +
           "(:status IS NULL OR e.status = :status)")
    Page<Equipment> findByConditions(@Param("name") String name,
                                      @Param("category") String category,
                                      @Param("status") EquipmentStatus status,
                                      Pageable pageable);
    
    @Query("SELECT e FROM Equipment e WHERE e.availableQuantity > 0")
    Page<Equipment> findAvailableEquipment(Pageable pageable);
}
