package tn.esprit.autoloc.DTO;

import java.time.LocalDate;

/**
 * Maintenance renvoyee par l'API : immatriculation du vehicule au lieu de l'objet Vehicule.
 */
public record MaintenanceResponseDTO(
        Long idMaintenance,
        LocalDate dateDebut,
        LocalDate dateFin,
        String description,
        String immatriculationVehicule
) {
}
