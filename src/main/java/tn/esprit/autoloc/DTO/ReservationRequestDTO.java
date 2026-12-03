package tn.esprit.autoloc.DTO;

import java.time.LocalDate;

import tn.esprit.autoloc.Entities.StatutReservation;

/**
 * Donnees envoyees pour creer / modifier une reservation.
 */
public record ReservationRequestDTO(
        LocalDate dateDebut,
        LocalDate dateFin,
        StatutReservation statut
) {
}
