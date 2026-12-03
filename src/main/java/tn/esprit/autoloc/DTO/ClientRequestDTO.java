package tn.esprit.autoloc.DTO;

import java.time.LocalDate;

/**
 * Donnees envoyees pour creer / modifier un client.
 */
public record ClientRequestDTO(
        String nom,
        String prenom,
        String email,
        String telephone,
        String numPermis,
        LocalDate dateInscription
) {
}
