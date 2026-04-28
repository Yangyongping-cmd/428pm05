package com.gym.service;

import com.gym.dto.EquipmentDTO;
import com.gym.entity.Equipment;
import com.gym.entity.enums.EquipmentStatus;
import com.gym.exception.BusinessException;
import com.gym.repository.EquipmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class EquipmentService {

    @Autowired
    private EquipmentRepository equipmentRepository;

    public List<Equipment> getAllEquipment() {
        return equipmentRepository.findAll();
    }

    public Page<Equipment> getAllEquipment(Pageable pageable) {
        return equipmentRepository.findAll(pageable);
    }

    public List<Equipment> getAvailableEquipment() {
        return equipmentRepository.findAvailableEquipment();
    }

    public Page<Equipment> getAvailableEquipment(Pageable pageable) {
        return equipmentRepository.findAvailableEquipment(pageable);
    }

    public Equipment getEquipmentById(Long id) {
        return equipmentRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "器材不存在"));
    }

    public List<String> getAllCategories() {
        return equipmentRepository.findAllCategories();
    }

    public List<Equipment> getEquipmentByCategory(String category) {
        return equipmentRepository.findByCategory(category);
    }

    public Page<Equipment> getEquipmentByCategory(String category, Pageable pageable) {
        return equipmentRepository.findByCategory(category, pageable);
    }

    public List<Equipment> getEquipmentByStatus(EquipmentStatus status) {
        return equipmentRepository.findByStatus(status);
    }

    public Page<Equipment> getEquipmentByStatus(EquipmentStatus status, Pageable pageable) {
        return equipmentRepository.findByStatus(status, pageable);
    }

    public Page<Equipment> searchEquipment(String name, String category, EquipmentStatus status, Pageable pageable) {
        return equipmentRepository.findByConditions(name, category, status, pageable);
    }

    @Transactional
    public Equipment createEquipment(EquipmentDTO equipmentDTO) {
        Equipment equipment = new Equipment();
        mapDTOToEquipment(equipmentDTO, equipment);
        equipment.setAvailableQuantity(equipment.getTotalQuantity());
        equipment.setBorrowedQuantity(0);
        equipment.setDamagedQuantity(0);
        return equipmentRepository.save(equipment);
    }

    @Transactional
    public Equipment updateEquipment(Long id, EquipmentDTO equipmentDTO) {
        Equipment equipment = equipmentRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "器材不存在"));
        
        Integer oldTotal = equipment.getTotalQuantity();
        Integer oldAvailable = equipment.getAvailableQuantity();
        Integer oldBorrowed = equipment.getBorrowedQuantity();
        Integer oldDamaged = equipment.getDamagedQuantity();
        
        mapDTOToEquipment(equipmentDTO, equipment);
        
        if (equipmentDTO.getTotalQuantity() != null) {
            int newTotal = equipmentDTO.getTotalQuantity();
            int quantityDiff = newTotal - oldTotal;
            
            if (quantityDiff < 0) {
                int maxReduce = oldAvailable;
                if (Math.abs(quantityDiff) > maxReduce) {
                    throw new BusinessException(400, "库存不足，无法减少到指定数量");
                }
            }
            
            equipment.setAvailableQuantity(oldAvailable + quantityDiff);
            equipment.setTotalQuantity(newTotal);
        }
        
        if (equipment.getAvailableQuantity() > 0 && equipment.getStatus() != EquipmentStatus.AVAILABLE) {
            equipment.setStatus(EquipmentStatus.AVAILABLE);
        }
        
        return equipmentRepository.save(equipment);
    }

    @Transactional
    public void deleteEquipment(Long id) {
        Equipment equipment = equipmentRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "器材不存在"));
        
        if (equipment.getBorrowedQuantity() > 0) {
            throw new BusinessException(400, "该器材还有未归还的，无法删除");
        }
        
        equipmentRepository.delete(equipment);
    }

    @Transactional
    public Equipment updateEquipmentStatus(Long id, EquipmentStatus status) {
        Equipment equipment = equipmentRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "器材不存在"));
        equipment.setStatus(status);
        return equipmentRepository.save(equipment);
    }

    private void mapDTOToEquipment(EquipmentDTO dto, Equipment equipment) {
        if (dto.getName() != null) {
            equipment.setName(dto.getName());
        }
        if (dto.getCategory() != null) {
            equipment.setCategory(dto.getCategory());
        }
        if (dto.getSpecification() != null) {
            equipment.setSpecification(dto.getSpecification());
        }
        if (dto.getPrice() != null) {
            equipment.setPrice(dto.getPrice());
        }
        if (dto.getTotalQuantity() != null) {
            equipment.setTotalQuantity(dto.getTotalQuantity());
        }
        if (dto.getAvailableQuantity() != null) {
            equipment.setAvailableQuantity(dto.getAvailableQuantity());
        }
        if (dto.getStatus() != null) {
            equipment.setStatus(dto.getStatus());
        }
        if (dto.getDescription() != null) {
            equipment.setDescription(dto.getDescription());
        }
    }
}
