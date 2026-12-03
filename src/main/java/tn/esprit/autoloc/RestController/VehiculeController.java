package tn.esprit.autoloc.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

import tn.esprit.autoloc.DTO.VehiculeRequestDTO;
import tn.esprit.autoloc.DTO.VehiculeResponseDTO;
import tn.esprit.autoloc.Mappers.VehiculeMapper;
import tn.esprit.autoloc.Services.IVehiculeService;

import java.util.List;

@Tag(
        name = "Vehicules",
        description = "Gestion des véhicules AutoLoc"
)
@RestController
@RequestMapping("/vehicules")
@RequiredArgsConstructor
public class VehiculeController {

    private final IVehiculeService vehiculeService;
    private final VehiculeMapper vehiculeMapper;

    // =========================
    // CRUD
    // =========================

    // 1. Lister tous les véhicules
    @Operation(summary = "Lister tous les véhicules")
    @ApiResponse(responseCode = "200", description = "Liste des véhicules récupérée")
    @GetMapping
    public List<VehiculeResponseDTO> findAll() {
        return vehiculeMapper.toDtoList(vehiculeService.findAll());
    }

    // 2. Consulter un véhicule
    @Operation(summary = "Consulter un véhicule par son identifiant")
    @ApiResponse(responseCode = "200", description = "Véhicule trouvé")
    @ApiResponse(responseCode = "404", description = "Véhicule introuvable")
    @GetMapping("/{id}")
    public VehiculeResponseDTO findById(@PathVariable Long id) {
        return vehiculeMapper.toDto(vehiculeService.findById(id));
    }

    // 3. Créer un véhicule
    @Operation(summary = "Créer un véhicule")
    @ApiResponse(responseCode = "201", description = "Véhicule créé")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VehiculeResponseDTO create(@Valid @RequestBody VehiculeRequestDTO vehicule) {
        return vehiculeMapper.toDto(vehiculeService.create(vehiculeMapper.toEntity(vehicule)));
    }

    // 4. Modifier un véhicule
    @Operation(summary = "Modifier un véhicule")
    @ApiResponse(responseCode = "200", description = "Véhicule modifié")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @ApiResponse(responseCode = "404", description = "Véhicule introuvable")
    @PutMapping("/{id}")
    public VehiculeResponseDTO update(
            @PathVariable Long id,
            @Valid @RequestBody VehiculeRequestDTO vehicule) {

        return vehiculeMapper.toDto(vehiculeService.update(id, vehiculeMapper.toEntity(vehicule)));
    }

    // 5. Supprimer un véhicule
    @Operation(summary = "Supprimer un véhicule")
    @ApiResponse(responseCode = "204", description = "Véhicule supprimé")
    @ApiResponse(responseCode = "404", description = "Véhicule introuvable")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable Long id) {
        vehiculeService.deleteById(id);
    }

    // =========================
    // AFFECTATION VEHICULE -> AGENCE
    // ManyToOne
    // =========================

    // 6. Affecter un véhicule à une agence
    @Operation(summary = "Affecter un véhicule à une agence")
    @ApiResponse(responseCode = "200", description = "Véhicule affecté à l'agence")
    @ApiResponse(responseCode = "404", description = "Véhicule ou agence introuvable")
    @PutMapping("/affecter-agence/{idVehicule}/{idAgence}")
    public VehiculeResponseDTO affecterVehicule(
            @PathVariable Long idVehicule,
            @PathVariable Long idAgence) {

        return vehiculeMapper.toDto(vehiculeService.affecterVehicule(idVehicule, idAgence));
    }

    // =========================
    // AFFECTATION EQUIPEMENT -> VEHICULE
    // ManyToMany
    // =========================

    // 7. Affecter un équipement à un véhicule
    @Operation(summary = "Affecter un équipement à un véhicule")
    @ApiResponse(responseCode = "200", description = "Equipement affecté au véhicule")
    @ApiResponse(responseCode = "404", description = "Véhicule ou équipement introuvable")
    @PutMapping("/affecter-equipement/{idVehicule}/{idEquipement}")
    public VehiculeResponseDTO affecterEquipement(
            @PathVariable Long idVehicule,
            @PathVariable Long idEquipement) {

        return vehiculeMapper.toDto(vehiculeService.affecterEquipement(idVehicule, idEquipement));
    }

    // =========================
    // DESAFFECTATION EQUIPEMENT -> VEHICULE
    // ManyToMany
    // =========================

    // 8. Désaffecter un équipement d'un véhicule
    @Operation(summary = "Désaffecter un équipement d'un véhicule")
    @ApiResponse(responseCode = "200", description = "Equipement désaffecté du véhicule")
    @ApiResponse(responseCode = "404", description = "Véhicule ou équipement introuvable")
    @PutMapping("/desaffecter-equipement/{idVehicule}/{idEquipement}")
    public VehiculeResponseDTO desaffecterEquipement(
            @PathVariable Long idVehicule,
            @PathVariable Long idEquipement) {

        return vehiculeMapper.toDto(vehiculeService.desaffecterEquipement(idVehicule, idEquipement));
    }
}