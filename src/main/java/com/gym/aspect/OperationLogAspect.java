package com.gym.aspect;

import com.alibaba.fastjson.JSON;
import com.gym.entity.OperationLog;
import com.gym.entity.User;
import com.gym.repository.OperationLogRepository;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.util.Arrays;

@Aspect
@Component
public class OperationLogAspect {

    private static final Logger logger = LoggerFactory.getLogger(OperationLogAspect.class);

    @Autowired
    private OperationLogRepository operationLogRepository;

    @Pointcut("@annotation(com.gym.annotation.OperationLog)")
    public void logPointcut() {}

    @Around("logPointcut()")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        long startTime = System.currentTimeMillis();
        Object result = null;
        Throwable throwable = null;
        
        try {
            result = point.proceed();
            return result;
        } catch (Throwable t) {
            throwable = t;
            throw t;
        } finally {
            long duration = System.currentTimeMillis() - startTime;
            saveOperationLog(point, result, throwable, duration);
        }
    }

    private void saveOperationLog(ProceedingJoinPoint point, Object result, Throwable throwable, long duration) {
        try {
            MethodSignature signature = (MethodSignature) point.getSignature();
            Method method = signature.getMethod();
            com.gym.annotation.OperationLog annotation = method.getAnnotation(com.gym.annotation.OperationLog.class);
            
            OperationLog log = new OperationLog();
            
            if (annotation != null) {
                log.setModule(annotation.module());
                log.setOperationType(annotation.operationType());
                log.setOperationDescription(annotation.description());
            }
            
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.getPrincipal() instanceof User) {
                User user = (User) authentication.getPrincipal();
                log.setUser(user);
                log.setUsername(user.getUsername());
                log.setUserRole(user.getRole().name());
            }
            
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                log.setRequestMethod(request.getMethod());
                log.setRequestUrl(request.getRequestURI());
                log.setIpAddress(getIpAddress(request));
            }
            
            Object[] args = point.getArgs();
            if (args != null && args.length > 0) {
                try {
                    log.setRequestParams(JSON.toJSONString(args));
                } catch (Exception e) {
                    log.setRequestParams(Arrays.toString(args));
                }
            }
            
            if (throwable != null) {
                log.setIsSuccess(false);
                log.setErrorMessage(throwable.getMessage());
            } else {
                log.setIsSuccess(true);
                if (result != null) {
                    try {
                        log.setResponseResult(JSON.toJSONString(result));
                    } catch (Exception e) {
                        log.setResponseResult(result.toString());
                    }
                }
            }
            
            log.setDuration(duration);
            operationLogRepository.save(log);
            
        } catch (Exception e) {
            logger.error("保存操作日志失败: {}", e.getMessage(), e);
        }
    }

    private String getIpAddress(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
