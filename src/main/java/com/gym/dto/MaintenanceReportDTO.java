package com.gym.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

public class MaintenanceReportDTO {
    private Long id;
    
    private Long equipmentId;
    
    private Long courtId;
    
    @NotBlank(message = "报修标题不能为空")
    @Size(max = 100, message = "标题长度不能超过100个字符")
    private String title;
    
    @NotBlank(message = "报修描述不能为空")
    @Size(max = 2000, message = "描述长度不能超过2000个字符")
    private String description;
    
    private String damageLevel;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getEquipmentId() {
        return equipmentId;
    }

    public void setEquipmentId(Long equipmentId) {
        this.equipmentId = equipmentId;
    }

    public Long getCourtId() {
        return courtId;
    }

    public void setCourtId(Long courtId) {
        this.courtId = courtId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getDamageLevel() {
        return damageLevel;
    }

    public void setDamageLevel(String damageLevel) {
        this.damageLevel = damageLevel;
    }
}
