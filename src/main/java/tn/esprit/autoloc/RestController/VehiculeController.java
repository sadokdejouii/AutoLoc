package tn.esprit.autoloc.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

import tn.esprit.autoloc.DTO.VehiculeRequestDTO;
import tn.esprit.autoloc.Entities.CategorieVehicule;
import tn.esprit.autoloc.DTO.VehiculeResponseDTO;
import tn.esprit.autoloc.Mappers.VehiculeMapper;
import tn.esprit.autoloc.Services.IVehiculeService;

import java.util.List;
import java.math.BigDecimal;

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

    // =========================
    // KEYWORDS SPRING DATA JPA (atelier complet)
    // =========================

    // 9. Partie I - Scenario 1 : findByMarque
    @Operation(summary = "Keywords - S1 (Partie I) : véhicules d'une marque précise (findByMarque)")
    @ApiResponse(responseCode = "200", description = "Liste des véhicules de cette marque (vide si aucun)")
    @GetMapping("/recherche/marque")
    public List<VehiculeResponseDTO> findByMarque(@RequestParam String marque) {
        return vehiculeMapper.toDtoList(vehiculeService.findByMarque(marque));
    }

    // 10. Partie I - Scenario 2 : findByCategorie
    @Operation(summary = "Keywords - S2 (Partie I) : véhicules d'une catégorie donnée (findByCategorie)")
    @ApiResponse(responseCode = "200", description = "Liste des véhicules de cette catégorie")
    @ApiResponse(responseCode = "400", description = "Catégorie inconnue")
    @GetMapping("/recherche/categorie")
    public List<VehiculeResponseDTO> findByCategorie(@RequestParam CategorieVehicule categorie) {
        return vehiculeMapper.toDtoList(vehiculeService.findByCategorie(categorie));
    }

    // 11. Partie I - Scenario 3 : findByStatut (DISPONIBLE)
    @Operation(summary = "Keywords - S3 (Partie I) : véhicules DISPONIBLES (findByStatut)")
    @ApiResponse(responseCode = "200", description = "Liste des véhicules disponibles")
    @GetMapping("/recherche/disponibles")
    public List<VehiculeResponseDTO> findDisponibles() {
        return vehiculeMapper.toDtoList(vehiculeService.findDisponibles());
    }

    // 12. Partie II - Scenario 5 : findByMarqueContaining
    @Operation(summary = "Keywords - S5 (Partie II) : véhicules dont la marque contient une chaîne (findByMarqueContaining)")
    @ApiResponse(responseCode = "200", description = "Liste des véhicules dont la marque contient la chaîne")
    @GetMapping("/recherche/marque-contient")
    public List<VehiculeResponseDTO> findByMarqueContenant(@RequestParam String chaine) {
        return vehiculeMapper.toDtoList(vehiculeService.findByMarqueContenant(chaine));
    }

    // 13. Partie II - Scenario 6 : findByModelStartingWith
    @Operation(summary = "Keywords - S6 (Partie II) : véhicules dont le modèle commence par une chaîne (findByModelStartingWith)")
    @ApiResponse(responseCode = "200", description = "Liste des véhicules dont le modèle commence par la chaîne")
    @GetMapping("/recherche/modele-commence")
    public List<VehiculeResponseDTO> findByModeleCommencantPar(@RequestParam String chaine) {
        return vehiculeMapper.toDtoList(vehiculeService.findByModeleCommencantPar(chaine));
    }

    // 14. Partie III - Scenario 8 : findByTarifJournalierGreaterThan
    @Operation(summary = "Keywords - S8 (Partie III) : véhicules dont le tarif est supérieur à une valeur (findByTarifJournalierGreaterThan)")
    @ApiResponse(responseCode = "200", description = "Liste des véhicules dont le tarif est strictement supérieur (100 DT par défaut)")
    @GetMapping("/recherche/tarif-superieur")
    public List<VehiculeResponseDTO> findByTarifSuperieurA(
            @RequestParam(defaultValue = "100") BigDecimal tarif) {
        return vehiculeMapper.toDtoList(vehiculeService.findByTarifSuperieurA(tarif));
    }

    // 15. Partie III - Scenario 9 : findByTarifJournalierLessThan
    @Operation(summary = "Keywords - S9 (Partie III) : véhicules dont le tarif est inférieur à une valeur (findByTarifJournalierLessThan)")
    @ApiResponse(responseCode = "200", description = "Liste des véhicules dont le tarif est strictement inférieur (50 DT par défaut)")
    @GetMapping("/recherche/tarif-inferieur")
    public List<VehiculeResponseDTO> findByTarifInferieurA(
            @RequestParam(defaultValue = "50") BigDecimal tarif) {
        return vehiculeMapper.toDtoList(vehiculeService.findByTarifInferieurA(tarif));
    }

    // 16. Partie III - Scenario 10 : findByTarifJournalierGreaterThanEqual
    @Operation(summary = "Keywords - S10 (Partie III) : véhicules dont le tarif est supérieur ou égal à une valeur (findByTarifJournalierGreaterThanEqual)")
    @ApiResponse(responseCode = "200", description = "Liste des véhicules dont le tarif est supérieur ou égal (80 DT par défaut)")
    @GetMapping("/recherche/tarif-superieur-ou-egal")
    public List<VehiculeResponseDTO> findByTarifSuperieurOuEgalA(
            @RequestParam(defaultValue = "80") BigDecimal tarif) {
        return vehiculeMapper.toDtoList(vehiculeService.findByTarifSuperieurOuEgalA(tarif));
    }

    // 17. Partie IV - Scenario 11 : findByMarqueAndStatut
    @Operation(summary = "Keywords - S11 (Partie IV) : véhicules DISPONIBLES d'une marque donnée (findByMarqueAndStatut)")
    @ApiResponse(responseCode = "200", description = "Liste des véhicules disponibles de cette marque")
    @GetMapping("/recherche/disponibles-par-marque")
    public List<VehiculeResponseDTO> findDisponiblesByMarque(@RequestParam String marque) {
        return vehiculeMapper.toDtoList(vehiculeService.findDisponiblesByMarque(marque));
    }

    // 18. Partie IV - Scenario 12 : findByCategorieOrCategorie
    @Operation(summary = "Keywords - S12 (Partie IV) : véhicules d'une catégorie OU d'une autre (findByCategorieOrCategorie)")
    @ApiResponse(responseCode = "200", description = "Liste des véhicules SUV ou BERLINE (par défaut)")
    @ApiResponse(responseCode = "400", description = "Catégorie inconnue")
    @GetMapping("/recherche/categorie-ou")
    public List<VehiculeResponseDTO> findByCategorieOu(
            @RequestParam(defaultValue = "SUV") CategorieVehicule categorie1,
            @RequestParam(defaultValue = "BERLINE") CategorieVehicule categorie2) {
        return vehiculeMapper.toDtoList(vehiculeService.findByCategorieOu(categorie1, categorie2));
    }

    // 19. Partie IV - Scenario 13 : findByMarqueAndTarifJournalierLessThan
    @Operation(summary = "Keywords - S13 (Partie IV) : véhicules d'une marque ET dont le tarif est inférieur à une valeur (findByMarqueAndTarifJournalierLessThan)")
    @ApiResponse(responseCode = "200", description = "Liste des véhicules de cette marque moins chers que le tarif (100 DT par défaut)")
    @GetMapping("/recherche/marque-tarif-inferieur")
    public List<VehiculeResponseDTO> findByMarqueEtTarifInferieurA(
            @RequestParam String marque,
            @RequestParam(defaultValue = "100") BigDecimal tarif) {
        return vehiculeMapper.toDtoList(vehiculeService.findByMarqueEtTarifInferieurA(marque, tarif));
    }

    // 20. Partie VI - Scenario 17 : findByStatutOrderByTarifJournalierAsc
    @Operation(summary = "Keywords - S17 (Partie VI) : véhicules DISPONIBLES triés par tarif croissant (findByStatutOrderByTarifJournalierAsc)")
    @ApiResponse(responseCode = "200", description = "Liste des véhicules disponibles du moins cher au plus cher")
    @GetMapping("/recherche/disponibles-tries-par-tarif")
    public List<VehiculeResponseDTO> findDisponiblesTriesParTarif() {
        return vehiculeMapper.toDtoList(vehiculeService.findDisponiblesTriesParTarif());
    }

    // 21. Partie VI - Scenario 18 : findAllByOrderByTarifJournalierDesc
    @Operation(summary = "Keywords - S18 (Partie VI) : tous les véhicules triés par tarif décroissant (findAllByOrderByTarifJournalierDesc)")
    @ApiResponse(responseCode = "200", description = "Liste de tous les véhicules du plus cher au moins cher")
    @GetMapping("/recherche/tries-par-tarif-decroissant")
    public List<VehiculeResponseDTO> findAllTriesParTarifDecroissant() {
        return vehiculeMapper.toDtoList(vehiculeService.findAllTriesParTarifDecroissant());
    }

    // =========================
    // JPQL
    // =========================

    // 22. JPQL 1 : vehicules d'une agence donnee
    @Operation(summary = "JPQL 1 : véhicules appartenant à une agence donnée (getVehiculesByAgence)")
    @ApiResponse(responseCode = "200", description = "Liste des véhicules de l'agence (vide si l'agence n'a aucun véhicule)")
    @ApiResponse(responseCode = "404", description = "Agence introuvable")
    @GetMapping("/agence/{idAgence}")
    public List<VehiculeResponseDTO> getVehiculesByAgence(@PathVariable Long idAgence) {
        return vehiculeMapper.toDtoList(vehiculeService.getVehiculesByAgence(idAgence));
    }
}
