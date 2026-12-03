package tn.esprit.autoloc.DTO;

import java.math.BigDecimal;

import tn.esprit.autoloc.Entities.CategorieVehicule;
import tn.esprit.autoloc.Entities.StatutVehicule;

/**
 * Donnees envoyees pour creer / modifier un vehicule (agence et equipements via les endpoints d'affectation).
 */
public record VehiculeRequestDTO(
        String immatriculation,
        String marque,
        String model,
        CategorieVehicule categorie,
        BigDecimal tarifJournalier,
        StatutVehicule statut
) {
}
