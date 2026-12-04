package tn.esprit.autoloc.Repositories;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.esprit.autoloc.Entities.Reservation;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface IReservationRepository extends JpaRepository<Reservation, Long> {

    // =========================
    // KEYWORDS SPRING DATA JPA (methodes derivees, sans JPQL ni SQL)
    // =========================

    // Partie V - Scenario 14 : reservations dont la date de debut est posterieure a une date donnee
    // SELECT r FROM Reservation r WHERE r.dateDebut > :date
    List<Reservation> findByDateDebutAfter(LocalDate date);

    // Partie V - Scenario 15 : reservations dont la date de fin est anterieure a une date donnee
    // SELECT r FROM Reservation r WHERE r.dateFin < :date
    List<Reservation> findByDateFinBefore(LocalDate date);

    // =========================
    // JPQL
    // =========================

    // JPQL 2 : reservations d'un client donne
    @Query("SELECT r FROM Reservation r WHERE r.client.idClient = :idClient")
    List<Reservation> getReservationsByClient(@Param("idClient") Long idClient);
}
