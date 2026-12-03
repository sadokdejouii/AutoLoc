package tn.esprit.autoloc.DTO;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Donnees envoyees pour creer / modifier une maintenance.
 * dateFin est optionnelle : une maintenance en cours n'a pas encore de date de fin.
 */
public record MaintenanceRequestDTO(

        @NotNull(message = "La date de début de la maintenance est obligatoire")
        LocalDate dateDebut,

        LocalDate dateFin,

        @NotBlank(message = "La description est obligatoire")
        @Size(min = 5, max = 255, message = "La description doit contenir entre 5 et 255 caractères")
        String description
) {
}
