package tn.esprit.autoloc.DTO;

/**
 * Equipement renvoye par l'API (sans la liste des vehicules : evite la boucle infinie).
 */
public record EquipementResponseDTO(
        Long idEquipement,
        String libelle
) {
}
