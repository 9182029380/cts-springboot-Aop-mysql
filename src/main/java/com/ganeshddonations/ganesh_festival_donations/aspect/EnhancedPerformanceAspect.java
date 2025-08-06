package com.ganeshddonations.ganesh_festival_donations.aspect;


import com.ganeshddonations.ganesh_festival_donations.annotation.PerformanceMonitor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.Map;

@Aspect
@Component
public class EnhancedPerformanceAspect {

    private static final Logger logger = LoggerFactory.getLogger(EnhancedPerformanceAspect.class);

    // Store performance metrics
    private final Map<String, PerformanceMetrics> methodMetrics = new ConcurrentHashMap<>();

    @Pointcut("@annotation(performanceMonitor)")
    public void performanceMonitorPointcut(PerformanceMonitor performanceMonitor) {}

    @Around("performanceMonitorPointcut(performanceMonitor)")
    public Object monitorPerformance(ProceedingJoinPoint joinPoint,
                                     PerformanceMonitor performanceMonitor) throws Throwable {

        String methodName = joinPoint.getSignature().toShortString();
        long startTime = System.currentTimeMillis();

        logger.info("🚀 PERFORMANCE MONITOR: Starting execution of method: {}", methodName);

        try {
            Object result = joinPoint.proceed();
            long executionTime = System.currentTimeMillis() - startTime;

            // Update metrics
            updateMetrics(methodName, executionTime);

            // Check threshold and log accordingly
            if (executionTime > performanceMonitor.threshold()) {
                logger.warn("⚠️  PERFORMANCE ALERT: Method '{}' took {} ms (threshold: {} ms) - SLOW EXECUTION!",
                        methodName, executionTime, performanceMonitor.threshold());
                logger.warn("📊 Method Stats: {}", getMethodStats(methodName));
            } else {
                logger.info("✅ PERFORMANCE OK: Method '{}' executed in {} ms (under threshold: {} ms)",
                        methodName, executionTime, performanceMonitor.threshold());
            }

            // Log detailed metrics every 10 calls
            PerformanceMetrics metrics = methodMetrics.get(methodName);
            if (metrics != null && metrics.getCallCount() % 10 == 0) {
                logger.info("📈 PERFORMANCE STATS for '{}': {}", methodName, metrics);
            }

            return result;

        } catch (Throwable throwable) {
            long executionTime = System.currentTimeMillis() - startTime;
            logger.error("❌ PERFORMANCE ERROR: Method '{}' failed after {} ms with exception: {}",
                    methodName, executionTime, throwable.getMessage());
            updateMetrics(methodName, executionTime);
            throw throwable;
        }
    }

    private void updateMetrics(String methodName, long executionTime) {
        methodMetrics.computeIfAbsent(methodName, k -> new PerformanceMetrics())
                .addExecution(executionTime);
    }

    private String getMethodStats(String methodName) {
        PerformanceMetrics metrics = methodMetrics.get(methodName);
        return metrics != null ? metrics.toString() : "No stats available";
    }

    // Get all performance metrics (useful for monitoring endpoints)
    public Map<String, PerformanceMetrics> getAllMetrics() {
        return new ConcurrentHashMap<>(methodMetrics);
    }

    // Performance Metrics inner class
    public static class PerformanceMetrics {
        private final AtomicLong callCount = new AtomicLong(0);
        private final AtomicLong totalTime = new AtomicLong(0);
        private volatile long minTime = Long.MAX_VALUE;
        private volatile long maxTime = Long.MIN_VALUE;

        public void addExecution(long executionTime) {
            callCount.incrementAndGet();
            totalTime.addAndGet(executionTime);

            synchronized (this) {
                if (executionTime < minTime) minTime = executionTime;
                if (executionTime > maxTime) maxTime = executionTime;
            }
        }

        public long getCallCount() { return callCount.get(); }
        public double getAverageTime() {
            return callCount.get() > 0 ? (double) totalTime.get() / callCount.get() : 0;
        }
        public long getMinTime() { return minTime == Long.MAX_VALUE ? 0 : minTime; }
        public long getMaxTime() { return maxTime == Long.MIN_VALUE ? 0 : maxTime; }
        public long getTotalTime() { return totalTime.get(); }

        @Override
        public String toString() {
            return String.format("Calls: %d, Avg: %.2fms, Min: %dms, Max: %dms, Total: %dms",
                    getCallCount(), getAverageTime(), getMinTime(), getMaxTime(), getTotalTime());
        }
    }
}
