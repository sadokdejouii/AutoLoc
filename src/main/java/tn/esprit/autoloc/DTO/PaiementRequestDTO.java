package tn.esprit.autoloc.DTO;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;

import tn.esprit.autoloc.Entities.ModePaiement;

/**
 * Paiement envoye a l'interieur d'un contrat (composition Contrat -> Paiement).
 */
public record PaiementRequestDTO(

        @NotNull(message = "Le montant du paiement est obligatoire")
        @Positive(message = "Le montant du paiement doit être strictement positif")
        BigDecimal montant,

        @NotNull(message = "La date du paiement est obligatoire")
        @PastOrPresent(message = "La date du paiement ne peut pas être dans le futur")
        LocalDate datePaiement,

        @NotNull(message = "Le mode de paiement est obligatoire (CARTE, ESPECES, VIREMENT)")
        ModePaiement modePaiement
) {
}
