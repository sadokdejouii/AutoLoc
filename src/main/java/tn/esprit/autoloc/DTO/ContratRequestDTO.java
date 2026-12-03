package tn.esprit.autoloc.DTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.PositiveOrZero;

/**
 * Donnees envoyees pour creer / modifier un contrat, avec ses paiements (optionnels).
 */
public record ContratRequestDTO(

        @NotNull(message = "La date de signature est obligatoire")
        @PastOrPresent(message = "La date de signature ne peut pas être dans le futur")
        LocalDate dateSignature,

        @NotNull(message = "Le montant total est obligatoire")
        @PositiveOrZero(message = "Le montant total ne peut pas être négatif")
        BigDecimal montantTotal,

        boolean valide,

        // @Valid sur l'element : chaque paiement de la liste est valide a son tour (validation en cascade)
        List<@Valid PaiementRequestDTO> paiements
) {
    public ContratRequestDTO {
        // Jamais de liste null : le contrat garde une liste vide si aucun paiement n'est envoye
        paiements = paiements == null ? List.of() : paiements;
    }
}
