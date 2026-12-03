package tn.esprit.autoloc.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import tn.esprit.autoloc.Entities.RoleEmploye;

/**
 * Donnees envoyees pour creer / modifier un employe (l'agence se gere via affecter / desaffecter).
 */
public record EmployeRequestDTO(

        @NotBlank(message = "Le nom de l'employé est obligatoire")
        @Size(min = 2, max = 50, message = "Le nom doit contenir entre 2 et 50 caractères")
        String nom,

        @NotBlank(message = "Le prénom de l'employé est obligatoire")
        @Size(min = 2, max = 50, message = "Le prénom doit contenir entre 2 et 50 caractères")
        String prenom,

        @NotNull(message = "Le rôle est obligatoire (AGENT ou MANAGER)")
        RoleEmploye role
) {
}
