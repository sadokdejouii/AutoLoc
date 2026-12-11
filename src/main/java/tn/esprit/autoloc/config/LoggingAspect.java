package tn.esprit.autoloc.config;

import java.util.Arrays;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

/**
 * TP01 - Aspect de journalisation.
 * S'applique a toutes les methodes de la couche service, sans toucher au code metier.
 */
@Slf4j
@Aspect
@Component
public class LoggingAspect {

    // @Before : avant chaque methode du package Services -> nom de la methode + valeurs des parametres
    @Before("execution(* tn.esprit.autoloc.Services.*.*(..))")
    public void logMethodEntry(JoinPoint joinPoint) {
        String name = joinPoint.getSignature().getName();
        log.info("In method : {} | parametres : {}", name, Arrays.toString(joinPoint.getArgs()));
    }

    // @After : apres chaque methode du package Services (succes ou exception, comme un finally)
    @After("execution(* tn.esprit.autoloc.Services.*.*(..))")
    public void logMethodExit(JoinPoint joinPoint) {
        String name = joinPoint.getSignature().getName();
        log.info("Out of method : {}", name);
    }
}
