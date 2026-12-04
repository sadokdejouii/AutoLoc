package tn.esprit.autoloc.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

import tn.esprit.autoloc.DTO.AgenceRequestDTO;
import tn.esprit.autoloc.DTO.AgenceResponseDTO;
import tn.esprit.autoloc.DTO.NombreVehiculesParAgenceDTO;
import tn.esprit.autoloc.Mappers.AgenceMapper;
import tn.esprit.autoloc.Services.IAgenceService;

import java.util.List;

@Tag(
        name = "Agences",
        description = "Gestion des agences AutoLoc"
)
@RestController
@RequestMapping("/agences")
@RequiredArgsConstructor
public class AgenceController {

    private final IAgenceService agenceService;
    private final AgenceMapper agenceMapper;

    // 1. Lister toutes les agences
    @Operation(summary = "Lister toutes les agences")
    @ApiResponse(
            responseCode = "200",
            description = "Liste des agences récupérée"
    )
    @GetMapping
    public List<AgenceResponseDTO> findAll() {
        return agenceMapper.toDtoList(agenceService.findAll());
    }

    // 2. Consulter une agence par son identifiant
    @Operation(summary = "Consulter une agence par son identifiant")
    @ApiResponse(
            responseCode = "200",
            description = "Agence trouvée"
    )
    @ApiResponse(
            responseCode = "404",
            description = "Agence introuvable"
    )
    @GetMapping("/{id}")
    public AgenceResponseDTO findById(@PathVariable Long id) {
        return agenceMapper.toDto(agenceService.findById(id));
    }

    // 3. Créer une nouvelle agence
    @Operation(summary = "Créer une nouvelle agence")
    @ApiResponse(
            responseCode = "201",
            description = "Agence créée"
    )
    @ApiResponse(
            responseCode = "400",
            description = "Données invalides"
    )
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AgenceResponseDTO create(@Valid @RequestBody AgenceRequestDTO agence) {
        return agenceMapper.toDto(agenceService.create(agenceMapper.toEntity(agence)));
    }

    // 4. Modifier une agence existante
    @Operation(summary = "Modifier une agence existante")
    @ApiResponse(
            responseCode = "200",
            description = "Agence modifiée"
    )
    @ApiResponse(
            responseCode = "400",
            description = "Données invalides"
    )
    @ApiResponse(
            responseCode = "404",
            description = "Agence introuvable"
    )
    @PutMapping("/{id}")
    public AgenceResponseDTO update(
            @PathVariable Long id,
            @Valid @RequestBody AgenceRequestDTO agence) {

        return agenceMapper.toDto(agenceService.update(id, agenceMapper.toEntity(agence)));
    }

    // 5. Supprimer une agence
    @Operation(summary = "Supprimer une agence")
    @ApiResponse(
            responseCode = "204",
            description = "Agence supprimée"
    )
    @ApiResponse(
            responseCode = "404",
            description = "Agence introuvable"
    )
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable Long id) {
        agenceService.deleteById(id);
    }

    // =========================
    // KEYWORDS SPRING DATA JPA
    // =========================

    // 6. Partie I - Scenario 4 : findByVille
    @Operation(summary = "Keywords - S4 (Partie I) : agences situées dans une ville donnée (findByVille)")
    @ApiResponse(responseCode = "200", description = "Liste des agences de cette ville")
    @GetMapping("/recherche/ville")
    public List<AgenceResponseDTO> findByVille(@RequestParam String ville) {
        return agenceMapper.toDtoList(agenceService.findByVille(ville));
    }

    // 7. Partie II - Scenario 7 : findByNomEndingWith
    @Operation(summary = "Keywords - S7 (Partie II) : agences dont le nom se termine par une chaîne (findByNomEndingWith)")
    @ApiResponse(responseCode = "200", description = "Liste des agences dont le nom se termine par la chaîne")
    @GetMapping("/recherche/nom-termine-par")
    public List<AgenceResponseDTO> findByNomSeTerminantPar(@RequestParam String chaine) {
        return agenceMapper.toDtoList(agenceService.findByNomSeTerminantPar(chaine));
    }

    // =========================
    // JPQL
    // =========================

    // 8. JPQL 3 : nombre de vehicules de chaque agence
    @Operation(summary = "JPQL 3 : nombre de véhicules de chaque agence (countVehiculesByAgence)")
    @ApiResponse(responseCode = "200", description = "Une ligne par agence, y compris les agences sans véhicule (0)")
    @GetMapping("/stats/nombre-vehicules")
    public List<NombreVehiculesParAgenceDTO> countVehiculesByAgence() {
        // chaque ligne contient : identifiant de l agence, nom, nombre de vehicules
        return agenceService.countVehiculesByAgence().stream()
                .map(ligne -> new NombreVehiculesParAgenceDTO(
                        (Long) ligne[0], (String) ligne[1], (Long) ligne[2]))
                .toList();
    }
}
