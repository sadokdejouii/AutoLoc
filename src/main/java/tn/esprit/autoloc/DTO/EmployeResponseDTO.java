package tn.esprit.autoloc.DTO;

import tn.esprit.autoloc.Entities.RoleEmploye;

/**
 * Employe renvoye par l'API : seulement le nom de son agence, pas l'objet Agence complet.
 */
public record EmployeResponseDTO(
        Long idEmploye,
        String nom,
        String prenom,
        RoleEmploye role,
        String nomAgence
) {
}
