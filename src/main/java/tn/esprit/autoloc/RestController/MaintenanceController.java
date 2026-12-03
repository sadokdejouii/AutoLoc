package tn.esprit.autoloc.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import tn.esprit.autoloc.DTO.MaintenanceRequestDTO;
import tn.esprit.autoloc.DTO.MaintenanceResponseDTO;
import tn.esprit.autoloc.Mappers.MaintenanceMapper;
import tn.esprit.autoloc.Services.IMaintenanceService;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
import java.util.List;

@Tag(name = "Maintenances", description = "Gestion des maintenances AutoLoc")
@RestController
@RequestMapping("/maintenances")
@RequiredArgsConstructor
public class MaintenanceController {
    private final IMaintenanceService service;
    private final MaintenanceMapper mapper;

    @Operation(summary = "Lister tous les maintenances")
    @ApiResponse(responseCode = "200", description = "Liste récupérée")
    @GetMapping
    public List<MaintenanceResponseDTO> findAll() { return mapper.toDtoList(service.findAll()); }

    @Operation(summary = "Consulter par identifiant")
    @ApiResponse(responseCode = "200", description = "Élément trouvé")
    @ApiResponse(responseCode = "404", description = "Élément introuvable")
    @GetMapping("/{id}")
    public MaintenanceResponseDTO findById(@PathVariable Long id) { return mapper.toDto(service.findById(id)); }

    @Operation(summary = "Créer")
    @ApiResponse(responseCode = "201", description = "Élément créé")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MaintenanceResponseDTO create(@Valid @RequestBody MaintenanceRequestDTO body) { return mapper.toDto(service.create(mapper.toEntity(body))); }

    @Operation(summary = "Modifier")
    @ApiResponse(responseCode = "200", description = "Élément modifié")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @ApiResponse(responseCode = "404", description = "Élément introuvable")
    @PutMapping("/{id}")
    public MaintenanceResponseDTO update(@PathVariable Long id, @Valid @RequestBody MaintenanceRequestDTO body) { return mapper.toDto(service.update(id, mapper.toEntity(body))); }

    @Operation(summary = "Supprimer")
    @ApiResponse(responseCode = "204", description = "Élément supprimé")
    @ApiResponse(responseCode = "404", description = "Élément introuvable")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable Long id) { service.deleteById(id); }

    // =========================
    // KEYWORDS SPRING DATA JPA
    // =========================

    // Partie V - Scenario 16 : findByDateFinBetween
    @Operation(summary = "Keywords - S16 (Partie V) : maintenances dont la date de fin est comprise entre deux dates (findByDateFinBetween)")
    @ApiResponse(responseCode = "200", description = "Liste des maintenances terminées entre 'debut' et 'fin' (bornes incluses, format yyyy-MM-dd)")
    @ApiResponse(responseCode = "400", description = "Date invalide ou 'fin' antérieure à 'debut'")
    @GetMapping("/recherche/date-fin-entre")
    public List<MaintenanceResponseDTO> findByDateFinEntre(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return mapper.toDtoList(service.findByDateFinEntre(debut, fin));
    }
}
