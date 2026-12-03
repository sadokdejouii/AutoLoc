package tn.esprit.autoloc.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Donnees envoyees par le client pour creer / modifier une agence.
 */
public record AgenceRequestDTO(

        @NotBlank(message = "Le nom de l'agence est obligatoire")
        @Size(min = 2, max = 50, message = "Le nom de l'agence doit contenir entre 2 et 50 caractères")
        String nom,

        @NotBlank(message = "La ville est obligatoire")
        String ville,

        @Size(max = 100, message = "L'adresse ne doit pas dépasser 100 caractères")
        String adresse,

        @Pattern(regexp = "^\\d{8}$", message = "Le téléphone doit contenir exactement 8 chiffres")
        String telephone
) {
}
