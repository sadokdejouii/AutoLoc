package tn.esprit.autoloc.DTO;

/**
 * Donnees d'une agence renvoyees par l'API.
 */
public record AgenceResponseDTO(
        Long idAgence,
        String nom,
        String ville,
        String adresse,
        String telephone
) {
}
