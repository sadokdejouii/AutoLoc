package tn.esprit.autoloc.RestController;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

import tn.esprit.autoloc.Entities.Vehicule;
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

    // 1. Lister tous les véhicules
    @Operation(summary = "Lister tous les véhicules")
    @ApiResponse(
            responseCode = "200",
            description = "Liste des véhicules récupérée"
    )
    @GetMapping
    public List<Vehicule> findAll() {
        return vehiculeService.findAll();
    }

    // 2. Consulter un véhicule par identifiant
    @Operation(summary = "Consulter un véhicule par son identifiant")
    @ApiResponse(
            responseCode = "200",
            description = "Véhicule trouvé"
    )
    @ApiResponse(
            responseCode = "404",
            description = "Véhicule introuvable"
    )
    @GetMapping("/{id}")
    public Vehicule findById(@PathVariable Long id) {
        return vehiculeService.findById(id);
    }

    // 3. Créer un véhicule
    @Operation(summary = "Créer un véhicule")
    @ApiResponse(
            responseCode = "201",
            description = "Véhicule créé"
    )
    @ApiResponse(
            responseCode = "400",
            description = "Données invalides"
    )
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Vehicule create(@RequestBody Vehicule vehicule) {
        return vehiculeService.create(vehicule);
    }

    // 4. Modifier un véhicule
    @Operation(summary = "Modifier un véhicule")
    @ApiResponse(
            responseCode = "200",
            description = "Véhicule modifié"
    )
    @ApiResponse(
            responseCode = "400",
            description = "Données invalides"
    )
    @ApiResponse(
            responseCode = "404",
            description = "Véhicule introuvable"
    )
    @PutMapping("/{id}")
    public Vehicule update(
            @PathVariable Long id,
            @RequestBody Vehicule vehicule) {

        return vehiculeService.update(id, vehicule);
    }

    // 5. Supprimer un véhicule
    @Operation(summary = "Supprimer un véhicule")
    @ApiResponse(
            responseCode = "204",
            description = "Véhicule supprimé"
    )
    @ApiResponse(
            responseCode = "404",
            description = "Véhicule introuvable"
    )
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable Long id) {
        vehiculeService.deleteById(id);
    }
}