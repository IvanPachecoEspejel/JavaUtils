package mx.ipe.software.logging.aop;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import mx.ipe.software.logging.annotation.AddMDC;

@Aspect
@Component
public class MDCAspect {

    @Around("@annotation(addMDC)")
    public Object putMdcValue(ProceedingJoinPoint pjp, AddMDC addMDC) throws Throwable {
        MDC.put(addMDC.key(), addMDC.value());
        try {
            return pjp.proceed();
        } finally {
            MDC.remove(addMDC.key());
        }
    }

}
