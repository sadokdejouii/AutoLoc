package tn.esprit.autoloc.DTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Contrat renvoye par l'API avec ses paiements.
 */
public record ContratResponseDTO(
        Long idContrat,
        LocalDate dateSignature,
        BigDecimal montantTotal,
        boolean valide,
        List<PaiementResponseDTO> paiements
) {
}
