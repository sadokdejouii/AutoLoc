package tn.esprit.autoloc.DTO;

/**
 * Une ligne du resultat JPQL 4 : nombre de reservations d'un client.
 * Construit a partir du Object[] {idClient, nom, prenom, COUNT(r)} renvoye par la requete.
 */
public record NombreReservationsParClientDTO(
        Long idClient,
        String nom,
        String prenom,
        Long nombreReservations
) {
}
