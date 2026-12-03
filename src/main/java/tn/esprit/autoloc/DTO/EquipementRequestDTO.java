package tn.esprit.autoloc.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Donnees envoyees pour creer / modifier un equipement.
 */
public record EquipementRequestDTO(

        @NotBlank(message = "Le libellé de l'équipement est obligatoire")
        @Size(min = 2, max = 50, message = "Le libellé doit contenir entre 2 et 50 caractères")
        String libelle
) {
}
