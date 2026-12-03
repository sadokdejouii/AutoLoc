package tn.esprit.autoloc.DTO;

import java.time.LocalDate;

/**
 * Donnees envoyees pour creer / modifier une maintenance.
 */
public record MaintenanceRequestDTO(
        LocalDate dateDebut,
        LocalDate dateFin,
        String description
) {
}
