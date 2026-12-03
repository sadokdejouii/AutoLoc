package tn.esprit.autoloc.DTO;

import java.time.LocalDate;

import tn.esprit.autoloc.Entities.StatutReservation;

/**
 * Reservation renvoyee par l'API : champs aplatis du client, du vehicule et du contrat.
 */
public record ReservationResponseDTO(
        Long idReservation,
        LocalDate dateDebut,
        LocalDate dateFin,
        StatutReservation statut,
        String nomClient,
        String immatriculationVehicule,
        Long idContrat
) {
}
