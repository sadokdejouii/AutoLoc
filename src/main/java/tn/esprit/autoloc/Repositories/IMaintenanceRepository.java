package tn.esprit.autoloc.Repositories;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.esprit.autoloc.Entities.Maintenance;

public interface IMaintenanceRepository extends JpaRepository<Maintenance, Long> {

    // =========================
    // KEYWORDS SPRING DATA JPA (methodes derivees, sans JPQL ni SQL)
    // =========================

    // Partie V - Scenario 16 : maintenances dont la date de fin est comprise entre deux dates
    // SELECT m FROM Maintenance m WHERE m.dateFin BETWEEN :debut AND :fin
    List<Maintenance> findByDateFinBetween(LocalDate debut, LocalDate fin);
}
