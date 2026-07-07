package com.search.api.log.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.search.api.log.entity.OperLog;
import com.search.api.log.mapper.OperLogMapper;
import com.search.common.annotation.Log;
import com.search.common.core.Result;
import com.search.common.core.SecurityUser;
import com.search.common.utils.SecurityUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;

@Aspect
@Component
@RequiredArgsConstructor
public class OperLogAspect {

    private static final Logger log = LoggerFactory.getLogger(OperLogAspect.class);

    private final OperLogMapper operLogMapper;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Around("@annotation(logAnnotation)")
    public Object around(ProceedingJoinPoint joinPoint, Log logAnnotation) throws Throwable {
        log.info("OperLogAspect intercepting method: {}, title={}, businessType={}",
                joinPoint.getSignature().toShortString(), logAnnotation.title(), logAnnotation.businessType());

long startTime = System.currentTimeMillis();
        OperLog operLog = new OperLog();
        operLog.setTitle(logAnnotation.title());
        operLog.setBusinessType(logAnnotation.businessType());
        operLog.setOperatorType(logAnnotation.operatorType());
        operLog.setRequestMethod("UNKNOWN");

        try {
            Object result = joinPoint.proceed();
            long costTime = System.currentTimeMillis() - startTime;
            operLog.setCostTime(costTime);
            operLog.setStatus("0");

            if (result instanceof Result<?> r) {
                operLog.setJsonResult(objectMapper.writeValueAsString(r));
            } else if (result != null) {
                operLog.setJsonResult(objectMapper.writeValueAsString(result));
            } else {
                operLog.setJsonResult("{}");
            }

            saveLog(operLog, joinPoint, logAnnotation);
            return result;

        } catch (Exception e) {
            long costTime = System.currentTimeMillis() - startTime;
            operLog.setCostTime(costTime);
            operLog.setStatus("1");

            String errorMsg = e.getMessage();
            if (errorMsg != null && errorMsg.length() > 500) {
                errorMsg = errorMsg.substring(0, 500);
            }
            operLog.setErrorMsg(errorMsg);

            saveLog(operLog, joinPoint, logAnnotation);
            throw e;
        }
    }

    private void saveLog(OperLog operLog, ProceedingJoinPoint joinPoint, Log logAnnotation) {
        try {
            ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs != null) {
                HttpServletRequest request = attrs.getRequest();
                operLog.setOperUrl(request.getRequestURI());
                operLog.setRequestMethod(request.getMethod());
                operLog.setOperIp(SecurityUtils.getIp());
                String userAgent = request.getHeader("User-Agent");
                if (StringUtils.hasText(userAgent)) {
                    operLog.setOperLocation(userAgent.length() > 500 ? userAgent.substring(0, 500) : userAgent);
                }
            }

            fillOperInfo(operLog);
            fillMethodParams(operLog, joinPoint, logAnnotation);

            log.info("Saving oper log: title={}, businessType={}, operName={}, operUrl={}, status={}",
                    operLog.getTitle(), operLog.getBusinessType(), operLog.getOperName(),
                    operLog.getOperUrl(), operLog.getStatus());

            int rows = operLogMapper.insert(operLog);
            log.info("Oper log inserted, rows affected: {}", rows);

        } catch (Exception e) {
            log.error("Failed to save oper log: title={}, error={}", operLog.getTitle(), e.getMessage(), e);
        }
    }

    private void fillOperInfo(OperLog operLog) {
        String username = SecurityUtils.getUsername();
        if (StringUtils.hasText(username)) {
            operLog.setOperName(username);
        }
        if (SecurityUtils.getAuthentication() != null) {
            Object principal = SecurityUtils.getAuthentication().getPrincipal();
            if (principal instanceof SecurityUser su && su.getUserId() != null) {
                operLog.setOperName(su.getUsername());
            }
        }
    }

    private void fillMethodParams(OperLog operLog, ProceedingJoinPoint joinPoint, Log logAnnotation) throws Exception {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        operLog.setMethod(method.getDeclaringClass().getName() + "." + method.getName());

        try {
            String params = objectMapper.writeValueAsString(joinPoint.getArgs());
            if (params != null && params.length() > 2000) {
                params = params.substring(0, 2000);
            }
            operLog.setOperParam(params != null ? params : "");
        } catch (Exception e) {
            operLog.setOperParam("");
        }
    }
}