package tn.esprit.autoloc.DTO;

import tn.esprit.autoloc.Entities.RoleEmploye;

/**
 * Donnees envoyees pour creer / modifier un employe (l'agence se gere via affecter / desaffecter).
 */
public record EmployeRequestDTO(
        String nom,
        String prenom,
        RoleEmploye role
) {
}
