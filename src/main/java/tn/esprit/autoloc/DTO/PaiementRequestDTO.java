package tn.esprit.autoloc.DTO;

import java.math.BigDecimal;
import java.time.LocalDate;

import tn.esprit.autoloc.Entities.ModePaiement;

/**
 * Paiement envoye a l'interieur d'un contrat (composition Contrat -> Paiement).
 */
public record PaiementRequestDTO(
        BigDecimal montant,
        LocalDate datePaiement,
        ModePaiement modePaiement
) {
}
