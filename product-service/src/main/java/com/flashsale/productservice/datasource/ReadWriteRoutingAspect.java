package com.flashsale.productservice.datasource;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ReadWriteRoutingAspect {

    private static final Logger log = LoggerFactory.getLogger(ReadWriteRoutingAspect.class);

    @Around("@annotation(com.flashsale.productservice.datasource.ReadOnlyRoute)")
    public Object routeRead(ProceedingJoinPoint joinPoint) throws Throwable {
        return proceedWithRoute(joinPoint, DataSourceType.SLAVE, "READ");
    }

    @Around("@annotation(com.flashsale.productservice.datasource.WriteRoute)")
    public Object routeWrite(ProceedingJoinPoint joinPoint) throws Throwable {
        return proceedWithRoute(joinPoint, DataSourceType.MASTER, "WRITE");
    }

    private Object proceedWithRoute(ProceedingJoinPoint joinPoint, DataSourceType dataSourceType, String routeLabel)
            throws Throwable {
        DataSourceContextHolder.set(dataSourceType);
        log.info("Route data source -> {} ({}) for {}",
                dataSourceType,
                routeLabel,
                joinPoint.getSignature().toShortString());
        try {
            return joinPoint.proceed();
        } finally {
            DataSourceContextHolder.clear();
        }
    }
}
