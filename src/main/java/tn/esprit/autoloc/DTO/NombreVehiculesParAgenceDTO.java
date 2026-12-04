package tn.esprit.autoloc.DTO;

/**
 * Une ligne du resultat JPQL 3 : nombre de vehicules d'une agence.
 * Construit a partir du Object[] {idAgence, nom, COUNT(v)} renvoye par la requete.
 */
public record NombreVehiculesParAgenceDTO(
        Long idAgence,
        String nomAgence,
        Long nombreVehicules
) {
}
