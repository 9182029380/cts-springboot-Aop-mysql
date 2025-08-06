package com.ganeshddonations.ganesh_festival_donations.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class LoggingAspect {

    private static final Logger logger = LoggerFactory.getLogger(LoggingAspect.class);

    @Pointcut("@annotation(com.ganeshdontations.annotation.LogExecution) || " +
            "@within(com.ganeshdontations.annotation.LogExecution)")
    public void logExecutionPointcut() {}

    @Pointcut("execution(* com.ganeshdontations.service.*.*(..))")
    public void serviceLayerPointcut() {}

    @Pointcut("execution(* com.ganeshdontations.controller.*.*(..))")
    public void controllerLayerPointcut() {}

    @Before("serviceLayerPointcut() || controllerLayerPointcut()")
    public void logMethodEntry(JoinPoint joinPoint) {
        logger.info("Entering method: {} with arguments: {}",
                joinPoint.getSignature().getName(), joinPoint.getArgs());
    }

    @AfterReturning(pointcut = "serviceLayerPointcut() || controllerLayerPointcut()",
            returning = "result")
    public void logMethodExit(JoinPoint joinPoint, Object result) {
        logger.info("Exiting method: {} with result: {}",
                joinPoint.getSignature().getName(), result);
    }

    @AfterThrowing(pointcut = "serviceLayerPointcut() || controllerLayerPointcut()",
            throwing = "exception")
    public void logException(JoinPoint joinPoint, Throwable exception) {
        logger.error("Exception in method: {} with message: {}",
                joinPoint.getSignature().getName(), exception.getMessage());
    }

    @Around("logExecutionPointcut()")
    public Object logExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        try {
            Object result = joinPoint.proceed();
            long executionTime = System.currentTimeMillis() - startTime;
            logger.info("Method {} executed in {} ms",
                    joinPoint.getSignature().getName(), executionTime);
            return result;
        } catch (Throwable throwable) {
            long executionTime = System.currentTimeMillis() - startTime;
            logger.error("Method {} failed after {} ms with exception: {}",
                    joinPoint.getSignature().getName(), executionTime, throwable.getMessage());
            throw throwable;
        }
    }
}
