package tn.esprit.autoloc.config;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

/**
 * TP03 - Aspect de gestion centralisee des exceptions.
 * Journalise toute exception levee par la couche service.
 * L'exception continue ensuite son chemin : c'est GlobalExceptionHandler qui construit la reponse HTTP.
 */
@Slf4j
@Aspect
@Component
public class ExceptionHandlingAspect {

    // @AfterThrowing : seulement si la methode leve une exception ; throwing = "ex" donne acces a l'exception
    @AfterThrowing(pointcut = "execution(* tn.esprit.autoloc.Services.*.*(..))", throwing = "ex")
    public void logException(JoinPoint joinPoint, Exception ex) {
        String name = joinPoint.getSignature().getName();
        log.error("Exception dans la methode {} : {} - {}", name, ex.getClass().getSimpleName(), ex.getMessage());
    }
}
