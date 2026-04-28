package com.gym.controller;

import com.gym.annotation.OperationLog;
import com.gym.common.Result;
import com.gym.dto.EquipmentDTO;
import com.gym.entity.Equipment;
import com.gym.entity.enums.EquipmentStatus;
import com.gym.service.EquipmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/equipment")
public class EquipmentController {

    @Autowired
    private EquipmentService equipmentService;

    @GetMapping
    public Result<List<Equipment>> getAllEquipment() {
        List<Equipment> equipmentList = equipmentService.getAllEquipment();
        return Result.success(equipmentList);
    }

    @GetMapping("/available")
    public Result<List<Equipment>> getAvailableEquipment() {
        List<Equipment> equipmentList = equipmentService.getAvailableEquipment();
        return Result.success(equipmentList);
    }

    @GetMapping("/categories")
    public Result<List<String>> getAllCategories() {
        List<String> categories = equipmentService.getAllCategories();
        return Result.success(categories);
    }

    @GetMapping("/category/{category}")
    public Result<List<Equipment>> getEquipmentByCategory(@PathVariable String category) {
        List<Equipment> equipmentList = equipmentService.getEquipmentByCategory(category);
        return Result.success(equipmentList);
    }

    @GetMapping("/{id}")
    public Result<Equipment> getEquipmentById(@PathVariable Long id) {
        Equipment equipment = equipmentService.getEquipmentById(id);
        return Result.success(equipment);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    @OperationLog(module = "器材管理", operationType = "创建", description = "创建新器材")
    public Result<Equipment> createEquipment(@Validated @RequestBody EquipmentDTO equipmentDTO) {
        Equipment equipment = equipmentService.createEquipment(equipmentDTO);
        return Result.success("创建成功", equipment);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    @OperationLog(module = "器材管理", operationType = "修改", description = "修改器材信息")
    public Result<Equipment> updateEquipment(@PathVariable Long id, @Validated @RequestBody EquipmentDTO equipmentDTO) {
        Equipment equipment = equipmentService.updateEquipment(id, equipmentDTO);
        return Result.success("修改成功", equipment);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    @OperationLog(module = "器材管理", operationType = "删除", description = "删除器材")
    public Result<Void> deleteEquipment(@PathVariable Long id) {
        equipmentService.deleteEquipment(id);
        return Result.success();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}/status")
    @OperationLog(module = "器材管理", operationType = "修改", description = "修改器材状态")
    public Result<Equipment> updateEquipmentStatus(@PathVariable Long id, @RequestParam EquipmentStatus status) {
        Equipment equipment = equipmentService.updateEquipmentStatus(id, status);
        return Result.success("状态修改成功", equipment);
    }
}
