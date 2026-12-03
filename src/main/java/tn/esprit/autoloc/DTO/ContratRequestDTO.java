package tn.esprit.autoloc.DTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Donnees envoyees pour creer / modifier un contrat, avec ses paiements (optionnels).
 */
public record ContratRequestDTO(
        LocalDate dateSignature,
        BigDecimal montantTotal,
        boolean valide,
        List<PaiementRequestDTO> paiements
) {
    public ContratRequestDTO {
        // Jamais de liste null : le contrat garde une liste vide si aucun paiement n'est envoye
        paiements = paiements == null ? List.of() : paiements;
    }
}
