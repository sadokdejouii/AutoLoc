package tn.esprit.autoloc.Scheduler;

import java.util.concurrent.TimeUnit;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import tn.esprit.autoloc.Services.IReservationService;
import tn.esprit.autoloc.Services.IVehiculeService;

/**
 * Taches planifiees d'AutoLoc (chapitre Spring Scheduler).
 * Actif grace a @EnableScheduling sur AutolocApplication.
 * Regles : chaque methode @Scheduled est void et sans parametre.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AutolocScheduler {

    private final IVehiculeService vehiculeService;
    private final IReservationService reservationService;

    // Les intervalles sont externalises dans application.properties (pas de nombre magique)
    // et le comptage utilise count() (SELECT COUNT) au lieu de findAll().size().

    // fixedRate : toutes les 30 s, comptees a partir du DEBUT de l'execution precedente
    @Scheduled(fixedRateString = "${autoloc.scheduler.fixed-rate-ms}")
    public void fixedRateMethod() {
        log.info("[fixedRate] Nombre total de vehicules : {}", vehiculeService.count());
    }

    // fixedDelay : 30 s d'attente apres la FIN de l'execution precedente
    @Scheduled(fixedDelayString = "${autoloc.scheduler.fixed-delay-ms}")
    public void fixedDelayMethod() {
        log.info("[fixedDelay] Nombre total de reservations : {}", reservationService.count());
    }

    // initialDelay + timeUnit : premiere execution 1 minute apres le demarrage, puis toutes les 5 minutes
    @Scheduled(initialDelayString = "${autoloc.scheduler.rapport.initial-delay-min}",
            fixedDelayString = "${autoloc.scheduler.rapport.fixed-delay-min}",
            timeUnit = TimeUnit.MINUTES)
    public void initialDelayMethod() {
        log.info("[initialDelay] Rapport periodique : l'application AutoLoc fonctionne");
    }

    // cron : au debut de chaque minute (seconde 0), heure de Tunis
    @Scheduled(cron = "${autoloc.scheduler.cron}", zone = "Africa/Tunis")
    public void cronMethod() {
        log.info("[cron] Vehicules disponibles a la location : {}", vehiculeService.findDisponibles().size());
    }
}
