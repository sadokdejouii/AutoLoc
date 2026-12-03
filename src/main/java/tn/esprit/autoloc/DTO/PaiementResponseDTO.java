package tn.esprit.autoloc.DTO;

import java.math.BigDecimal;
import java.time.LocalDate;

import tn.esprit.autoloc.Entities.ModePaiement;

/**
 * Paiement renvoye par l'API : seulement l'id du contrat.
 */
public record PaiementResponseDTO(
        Long idPaiement,
        BigDecimal montant,
        LocalDate datePaiement,
        ModePaiement modePaiement,
        Long idContrat
) {
}
