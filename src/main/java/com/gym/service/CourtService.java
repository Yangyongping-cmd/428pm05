package com.gym.service;

import com.gym.dto.CourtDTO;
import com.gym.entity.Court;
import com.gym.entity.enums.CourtStatus;
import com.gym.exception.BusinessException;
import com.gym.repository.CourtRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class CourtService {

    @Autowired
    private CourtRepository courtRepository;

    public List<Court> getAllCourts() {
        return courtRepository.findAll();
    }

    public Page<Court> getAllCourts(Pageable pageable) {
        return courtRepository.findAll(pageable);
    }

    public List<Court> getAvailableCourts() {
        return courtRepository.findAvailableCourts();
    }

    public Page<Court> getAvailableCourts(Pageable pageable) {
        return courtRepository.findAvailableCourts(pageable);
    }

    public Court getCourtById(Long id) {
        return courtRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "场地不存在"));
    }

    public List<String> getAllCourtTypes() {
        return courtRepository.findAllTypes();
    }

    public List<Court> getCourtsByType(String type) {
        return courtRepository.findByType(type);
    }

    public Page<Court> getCourtsByType(String type, Pageable pageable) {
        return courtRepository.findByType(type, pageable);
    }

    public List<Court> getCourtsByStatus(CourtStatus status) {
        return courtRepository.findByStatus(status);
    }

    public Page<Court> getCourtsByStatus(CourtStatus status, Pageable pageable) {
        return courtRepository.findByStatus(status, pageable);
    }

    public Page<Court> searchCourts(String name, String type, CourtStatus status, Pageable pageable) {
        return courtRepository.findByConditions(name, type, status, pageable);
    }

    @Transactional
    public Court createCourt(CourtDTO courtDTO) {
        Court court = new Court();
        mapDTOToCourt(courtDTO, court);
        return courtRepository.save(court);
    }

    @Transactional
    public Court updateCourt(Long id, CourtDTO courtDTO) {
        Court court = courtRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "场地不存在"));
        mapDTOToCourt(courtDTO, court);
        return courtRepository.save(court);
    }

    @Transactional
    public void deleteCourt(Long id) {
        Court court = courtRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "场地不存在"));
        courtRepository.delete(court);
    }

    @Transactional
    public Court updateCourtStatus(Long id, CourtStatus status) {
        Court court = courtRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "场地不存在"));
        court.setStatus(status);
        return courtRepository.save(court);
    }

    private void mapDTOToCourt(CourtDTO dto, Court court) {
        if (dto.getName() != null) {
            court.setName(dto.getName());
        }
        if (dto.getType() != null) {
            court.setType(dto.getType());
        }
        if (dto.getDescription() != null) {
            court.setDescription(dto.getDescription());
        }
        if (dto.getPricePerHour() != null) {
            court.setPricePerHour(dto.getPricePerHour());
        }
        if (dto.getCapacity() != null) {
            court.setCapacity(dto.getCapacity());
        }
        if (dto.getStatus() != null) {
            court.setStatus(dto.getStatus());
        }
        if (dto.getRules() != null) {
            court.setRules(dto.getRules());
        }
        if (dto.getOpenTime() != null) {
            court.setOpenTime(dto.getOpenTime());
        }
        if (dto.getCloseTime() != null) {
            court.setCloseTime(dto.getCloseTime());
        }
    }
}
