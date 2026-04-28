package com.gym.repository;

import com.gym.entity.Equipment;
import com.gym.entity.enums.EquipmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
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
}
