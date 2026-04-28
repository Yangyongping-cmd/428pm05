package com.gym.service;

import com.gym.entity.OperationLog;
import com.gym.exception.BusinessException;
import com.gym.repository.OperationLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class OperationLogService {

    @Autowired
    private OperationLogRepository operationLogRepository;

    public Page<OperationLog> getOperationLogs(Pageable pageable) {
        return operationLogRepository.findAll(pageable);
    }

    public OperationLog getOperationLogById(Long id) {
        return operationLogRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "操作日志不存在"));
    }

    public Page<OperationLog> getOperationLogsByUserId(Long userId, Pageable pageable) {
        return operationLogRepository.findByUserId(userId, pageable);
    }

    public Page<OperationLog> getOperationLogsByModule(String module, Pageable pageable) {
        return operationLogRepository.findByModule(module, pageable);
    }

    public Page<OperationLog> getOperationLogsByStatus(Boolean isSuccess, Pageable pageable) {
        return operationLogRepository.findByIsSuccess(isSuccess, pageable);
    }

    public Page<OperationLog> getOperationLogsByDateRange(LocalDateTime startTime, 
                                                             LocalDateTime endTime, 
                                                             Pageable pageable) {
        return operationLogRepository.findByDateRange(startTime, endTime, pageable);
    }

    public Page<OperationLog> searchOperationLogs(Long userId,
                                                    String module,
                                                    Boolean isSuccess,
                                                    LocalDateTime startTime,
                                                    LocalDateTime endTime,
                                                    Pageable pageable) {
        return operationLogRepository.findByConditions(userId, module, isSuccess, startTime, endTime, pageable);
    }

    public List<OperationLog> getRecentOperationLogs(int limit) {
        return operationLogRepository.findAll(Sort.by(Sort.Direction.DESC, "createTime"))
                .stream()
                .limit(limit)
                .toList();
    }

    public void deleteOperationLog(Long id) {
        if (!operationLogRepository.existsById(id)) {
            throw new BusinessException(404, "操作日志不存在");
        }
        operationLogRepository.deleteById(id);
    }

    public void deleteOperationLogsByDateRange(LocalDateTime startTime, LocalDateTime endTime) {
        List<OperationLog> logs = operationLogRepository.findByDateRange(startTime, endTime);
        operationLogRepository.deleteAll(logs);
    }
}
