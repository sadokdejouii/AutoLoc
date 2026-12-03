package tn.esprit.autoloc.DTO;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

import tn.esprit.autoloc.Entities.CategorieVehicule;
import tn.esprit.autoloc.Entities.StatutVehicule;

/**
 * Donnees envoyees pour creer / modifier un vehicule (agence et equipements via les endpoints d'affectation).
 */
public record VehiculeRequestDTO(

        @NotBlank(message = "L'immatriculation est obligatoire")
        @Pattern(regexp = "^\\d{1,3}TU\\d{1,4}$",
                message = "Immatriculation invalide (format tunisien attendu, ex : 123TU4567)")
        String immatriculation,

        @NotBlank(message = "La marque est obligatoire")
        String marque,

        @NotBlank(message = "Le modèle est obligatoire")
        String model,

        @NotNull(message = "La catégorie est obligatoire (CITADINE, BERLINE, SUV, UTILITAIRE)")
        CategorieVehicule categorie,

        @NotNull(message = "Le tarif journalier est obligatoire")
        @Positive(message = "Le tarif journalier doit être strictement positif")
        BigDecimal tarifJournalier,

        @NotNull(message = "Le statut est obligatoire (DISPONIBLE, LOUE, MAINTENANCE)")
        StatutVehicule statut
) {
}
