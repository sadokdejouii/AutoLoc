package tn.esprit.autoloc.Services;

import tn.esprit.autoloc.Entities.Reservation;

import java.time.LocalDate;
import java.util.List;

public interface IReservationService {
    Reservation create(Reservation reservation);
    Reservation findById(Long id);
    List<Reservation> findAll();
    long count();   // SELECT COUNT(*) : evite findAll().size() (chapitre Qualite)
    Reservation update(Long id, Reservation reservation);
    void deleteById(Long id);

    // Keywords Spring Data JPA
    List<Reservation> findByDateDebutApres(LocalDate date);   // 14
    List<Reservation> findByDateFinAvant(LocalDate date);     // 15

    // JPQL
    List<Reservation> getReservationsByClient(Long idClient);
}
