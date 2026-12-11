package tn.esprit.autoloc.config;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * TP02 - Aspect de mesure de performance.
 * Mesure le temps d'execution de chaque methode de la couche service.
 */
@Slf4j
@Aspect
@Component
public class PerformanceAspect {

    // seuil externalise dans application.properties (autoloc.performance.seuil-lent-ms)
    @Value("${autoloc.performance.seuil-lent-ms:1000}")
    private long seuilLentMs;

    // @Around : enveloppe la methode -> chrono avant, proceed(), chrono apres
    @Around("execution(* tn.esprit.autoloc.Services.*.*(..))")
    public Object profile(ProceedingJoinPoint pjp) throws Throwable {
        long start = System.currentTimeMillis();
        Object obj = pjp.proceed();   // execute la vraie methode
        long elapsedTime = System.currentTimeMillis() - start;

        String name = pjp.getSignature().getName();
        if (elapsedTime > seuilLentMs) {
            log.warn("Methode LENTE : {} a pris {} milliseconds (seuil {} ms)", name, elapsedTime, seuilLentMs);
        } else {
            log.info("Method execution time : {} -> {} milliseconds.", name, elapsedTime);
        }
        return obj;   // on renvoie le resultat de la methode interceptee
    }
}
