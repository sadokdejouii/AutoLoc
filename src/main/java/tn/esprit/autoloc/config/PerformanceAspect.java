package tn.esprit.autoloc.config;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

/**
 * TP02 - Aspect de mesure de performance.
 * Mesure le temps d'execution de chaque methode de la couche service.
 */
@Slf4j
@Aspect
@Component
public class PerformanceAspect {

    private static final long SEUIL_LENT_MS = 1000;

    // @Around : enveloppe la methode -> chrono avant, proceed(), chrono apres
    @Around("execution(* tn.esprit.autoloc.Services.*.*(..))")
    public Object profile(ProceedingJoinPoint pjp) throws Throwable {
        long start = System.currentTimeMillis();
        Object obj = pjp.proceed();   // execute la vraie methode
        long elapsedTime = System.currentTimeMillis() - start;

        String name = pjp.getSignature().getName();
        if (elapsedTime > SEUIL_LENT_MS) {
            log.warn("Methode LENTE : {} a pris {} milliseconds (seuil {} ms)", name, elapsedTime, SEUIL_LENT_MS);
        } else {
            log.info("Method execution time : {} -> {} milliseconds.", name, elapsedTime);
        }
        return obj;   // on renvoie le resultat de la methode interceptee
    }
}
