package tn.esprit.autoloc.DTO;

import java.time.LocalDate;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;

import tn.esprit.autoloc.Entities.StatutReservation;

/**
 * Donnees envoyees pour creer / modifier une reservation.
 * La regle "dateFin apres dateDebut" reste verifiee dans ReservationServiceImpl.verifier().
 */
public record ReservationRequestDTO(

        @NotNull(message = "La date de début est obligatoire")
        @FutureOrPresent(message = "La date de début doit être aujourd'hui ou dans le futur")
        LocalDate dateDebut,

        @NotNull(message = "La date de fin est obligatoire")
        @FutureOrPresent(message = "La date de fin doit être aujourd'hui ou dans le futur")
        LocalDate dateFin,

        @NotNull(message = "Le statut est obligatoire (EN_ATTENTE, CONFIRMEE, ANNULEE, TERMINEE)")
        StatutReservation statut
) {
}
