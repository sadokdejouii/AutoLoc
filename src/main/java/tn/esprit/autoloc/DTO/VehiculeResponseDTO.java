package tn.esprit.autoloc.DTO;

import java.math.BigDecimal;
import java.util.List;

import tn.esprit.autoloc.Entities.CategorieVehicule;
import tn.esprit.autoloc.Entities.StatutVehicule;

/**
 * Vehicule renvoye par l'API : nom de l'agence + equipements, sans reservations ni maintenances.
 */
public record VehiculeResponseDTO(
        Long idVehicule,
        String immatriculation,
        String marque,
        String model,
        CategorieVehicule categorie,
        BigDecimal tarifJournalier,
        StatutVehicule statut,
        String nomAgence,
        List<EquipementResponseDTO> equipements
) {
}
