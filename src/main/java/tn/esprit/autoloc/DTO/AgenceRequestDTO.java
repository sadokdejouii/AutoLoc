package tn.esprit.autoloc.DTO;

/**
 * Donnees envoyees par le client pour creer / modifier une agence.
 */
public record AgenceRequestDTO(
        String nom,
        String ville,
        String adresse,
        String telephone
) {
}
