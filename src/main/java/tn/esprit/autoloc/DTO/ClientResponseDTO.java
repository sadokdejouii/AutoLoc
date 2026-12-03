package tn.esprit.autoloc.DTO;

import java.time.LocalDate;

/**
 * Client renvoye par l'API : numPermis n'est PAS expose (donnee sensible).
 */
public record ClientResponseDTO(
        Long idClient,
        String nom,
        String prenom,
        String email,
        String telephone,
        LocalDate dateInscription
) {
}
