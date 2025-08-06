package com.ganeshddonations.ganesh_festival_donations.aspect;


import com.ganeshddonations.ganesh_festival_donations.annotation.PerformanceMonitor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class PerformanceAspect {

    private static final Logger logger = LoggerFactory.getLogger(PerformanceAspect.class);

    @Pointcut("@annotation(performanceMonitor)")
    public void performanceMonitorPointcut(PerformanceMonitor performanceMonitor) {}

    @Around("performanceMonitorPointcut(performanceMonitor)")
    public Object monitorPerformance(ProceedingJoinPoint joinPoint,
                                     PerformanceMonitor performanceMonitor) throws Throwable {
        long startTime = System.currentTimeMillis();

        try {
            Object result = joinPoint.proceed();
            long executionTime = System.currentTimeMillis() - startTime;

            if (executionTime > performanceMonitor.threshold()) {
                logger.warn("PERFORMANCE ALERT: Method {} took {} ms (threshold: {} ms)",
                        joinPoint.getSignature().getName(), executionTime, performanceMonitor.threshold());
            } else {
                logger.debug("Method {} executed in {} ms",
                        joinPoint.getSignature().getName(), executionTime);
            }

            return result;
        } catch (Throwable throwable) {
            long executionTime = System.currentTimeMillis() - startTime;
            logger.error("Method {} failed after {} ms",
                    joinPoint.getSignature().getName(), executionTime);
            throw throwable;
        }
    }
}
