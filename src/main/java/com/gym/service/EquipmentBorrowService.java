package com.gym.service;

import com.gym.dto.EquipmentBorrowDTO;
import com.gym.entity.Equipment;
import com.gym.entity.EquipmentBorrow;
import com.gym.entity.User;
import com.gym.entity.enums.BorrowStatus;
import com.gym.entity.enums.EquipmentStatus;
import com.gym.exception.BusinessException;
import com.gym.repository.EquipmentBorrowRepository;
import com.gym.repository.EquipmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class EquipmentBorrowService {

    @Autowired
    private EquipmentBorrowRepository borrowRepository;

    @Autowired
    private EquipmentRepository equipmentRepository;

    public List<EquipmentBorrow> getAllBorrows() {
        return borrowRepository.findAll();
    }

    public List<EquipmentBorrow> getBorrowsByUser(Long userId) {
        return borrowRepository.findByUserId(userId);
    }

    public List<EquipmentBorrow> getBorrowsByStatus(BorrowStatus status) {
        return borrowRepository.findByStatus(status);
    }

    public List<EquipmentBorrow> getBorrowsByEquipment(Long equipmentId) {
        return borrowRepository.findByEquipmentId(equipmentId);
    }

    public EquipmentBorrow getBorrowById(Long id) {
        return borrowRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "借用记录不存在"));
    }

    @Transactional
    public EquipmentBorrow borrowEquipment(User user, EquipmentBorrowDTO borrowDTO) {
        Equipment equipment = equipmentRepository.findById(borrowDTO.getEquipmentId())
                .orElseThrow(() -> new BusinessException(404, "器材不存在"));

        if (equipment.getStatus() != EquipmentStatus.AVAILABLE) {
            throw new BusinessException(400, "该器材当前不可借用");
        }

        int borrowQuantity = borrowDTO.getQuantity();
        if (borrowQuantity > equipment.getAvailableQuantity()) {
            throw new BusinessException(400, "库存不足，可用数量: " + equipment.getAvailableQuantity());
        }

        EquipmentBorrow borrow = new EquipmentBorrow();
        borrow.setUser(user);
        borrow.setEquipment(equipment);
        borrow.setQuantity(borrowQuantity);
        borrow.setStatus(BorrowStatus.BORROWED);
        borrow.setBorrowTime(LocalDateTime.now());
        borrow.setExpectedReturnTime(borrowDTO.getExpectedReturnTime());
        borrow.setBorrowRemark(borrowDTO.getBorrowRemark());

        equipment.setAvailableQuantity(equipment.getAvailableQuantity() - borrowQuantity);
        equipment.setBorrowedQuantity(equipment.getBorrowedQuantity() + borrowQuantity);
        
        if (equipment.getAvailableQuantity() == 0) {
            equipment.setStatus(EquipmentStatus.BORROWED);
        }

        equipmentRepository.save(equipment);
        return borrowRepository.save(borrow);
    }

    @Transactional
    public EquipmentBorrow returnEquipment(Long borrowId, String returnRemark, boolean isDamaged) {
        EquipmentBorrow borrow = borrowRepository.findById(borrowId)
                .orElseThrow(() -> new BusinessException(404, "借用记录不存在"));

        if (borrow.getStatus() != BorrowStatus.BORROWED) {
            throw new BusinessException(400, "该借用记录已归还或已损坏");
        }

        Equipment equipment = borrow.getEquipment();
        int returnQuantity = borrow.getQuantity();

        borrow.setReturnTime(LocalDateTime.now());
        borrow.setReturnRemark(returnRemark);

        if (isDamaged) {
            borrow.setStatus(BorrowStatus.DAMAGED);
            equipment.setDamagedQuantity(equipment.getDamagedQuantity() + returnQuantity);
            equipment.setBorrowedQuantity(equipment.getBorrowedQuantity() - returnQuantity);
            equipment.setStatus(EquipmentStatus.DAMAGED);
        } else {
            borrow.setStatus(BorrowStatus.RETURNED);
            equipment.setAvailableQuantity(equipment.getAvailableQuantity() + returnQuantity);
            equipment.setBorrowedQuantity(equipment.getBorrowedQuantity() - returnQuantity);
            
            if (equipment.getAvailableQuantity() > 0 && equipment.getStatus() != EquipmentStatus.AVAILABLE) {
                equipment.setStatus(EquipmentStatus.AVAILABLE);
            }
        }

        equipmentRepository.save(equipment);
        return borrowRepository.save(borrow);
    }

    @Transactional
    public EquipmentBorrow userReturnEquipment(User user, Long borrowId, String returnRemark) {
        EquipmentBorrow borrow = borrowRepository.findById(borrowId)
                .orElseThrow(() -> new BusinessException(404, "借用记录不存在"));

        if (!borrow.getUser().getId().equals(user.getId())) {
            throw new BusinessException(403, "无权限归还该器材");
        }

        return returnEquipment(borrowId, returnRemark, false);
    }

    public List<EquipmentBorrow> getMyBorrows(User user) {
        return borrowRepository.findByUserId(user.getId());
    }

    public List<EquipmentBorrow> getMyActiveBorrows(User user) {
        return borrowRepository.findByUserIdAndStatus(user.getId(), BorrowStatus.BORROWED);
    }

    public List<EquipmentBorrow> getBorrowsByDateRange(LocalDateTime startTime, LocalDateTime endTime) {
        return borrowRepository.findByDateRange(startTime, endTime);
    }
}
