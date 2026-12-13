package vn.moc.orderapi.measure;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronizationManager;

// Aspect: code that runs "around" every method with @Timed, without editing each method.
// Spring creates a proxy for any bean that has a matching method; the proxy calls aroundTimed instead of the real method.
// @Order(HIGHEST_PRECEDENCE): this aspect sits OUTSIDE the transaction proxy (the transaction has the lowest order),
// so the measured time includes the commit.
@Aspect
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class TimedAspect {

    private static final Logger log = LoggerFactory.getLogger(TimedAspect.class);

    private final long thresholdMs;

    public TimedAspect(@Value("${moc.timed.threshold-ms:500}") long thresholdMs) {
        this.thresholdMs = thresholdMs;
    }

    @Around("@annotation(vn.moc.orderapi.measure.Timed)")
    public Object aroundTimed(ProceedingJoinPoint joinPoint) throws Throwable {
        String ten = joinPoint.getSignature().getDeclaringType().getSimpleName() + "." + joinPoint.getSignature().getName();
        boolean coTransaction = TransactionSynchronizationManager.isActualTransactionActive();
        long start = System.nanoTime();
        try {
            return joinPoint.proceed();                 // call on: the transaction proxy (if any), then the real method
        } finally {
            long ms = (System.nanoTime() - start) / 1_000_000;
            if (ms >= thresholdMs) {
                log.warn("Slow: {} took {} ms (threshold {} ms)", ten, ms, thresholdMs);
            } else {
                log.debug("{} took {} ms, a transaction existed when entering the aspect: {}", ten, ms, coTransaction);
            }
        }
    }
}
