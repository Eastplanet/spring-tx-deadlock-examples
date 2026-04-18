package com.example.demo.exam3;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.transaction.annotation.Propagation.REQUIRES_NEW;

@Slf4j
@Aspect
//@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class TransactionRoutingAspect {

    @Around("@annotation(org.springframework.transaction.annotation.Transactional)")
    public Object route(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Transactional transactional = signature.getMethod().getAnnotation(Transactional.class);

        DataSourceType previous = DataSourceContextHolder.get();
        try {
            if (transactional.propagation() == REQUIRES_NEW) {
                log.info("REQUIRES_NEW detected → switching to B_CONNECTION");
                DataSourceContextHolder.set(DataSourceType.B_CONNECTION);
            } else if (previous == null) {
                log.info("Default transaction → using A_CONNECTION");
                DataSourceContextHolder.set(DataSourceType.A_CONNECTION);
            }
            return joinPoint.proceed();
        } finally {
            DataSourceContextHolder.set(previous);
        }
    }
}
