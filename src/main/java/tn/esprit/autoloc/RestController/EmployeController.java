package tn.esprit.autoloc.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

import tn.esprit.autoloc.DTO.EmployeRequestDTO;
import tn.esprit.autoloc.DTO.EmployeResponseDTO;
import tn.esprit.autoloc.Mappers.EmployeMapper;
import tn.esprit.autoloc.Services.IEmployeService;

import java.util.List;

@Tag(
        name = "Employes",
        description = "Gestion des employés AutoLoc"
)
@RestController
@RequestMapping("/employes")
@RequiredArgsConstructor
public class EmployeController {

    private final IEmployeService employeService;
    private final EmployeMapper employeMapper;

    // =========================
    // CRUD
    // =========================

    // 1. Lister tous les employés
    @Operation(summary = "Lister tous les employés")
    @ApiResponse(responseCode = "200", description = "Liste des employés récupérée")
    @GetMapping
    public List<EmployeResponseDTO> findAll() {
        return employeMapper.toDtoList(employeService.findAll());
    }

    // 2. Consulter un employé
    @Operation(summary = "Consulter un employé par son identifiant")
    @ApiResponse(responseCode = "200", description = "Employé trouvé")
    @ApiResponse(responseCode = "404", description = "Employé introuvable")
    @GetMapping("/{id}")
    public EmployeResponseDTO findById(@PathVariable Long id) {
        return employeMapper.toDto(employeService.findById(id));
    }

    // 3. Créer un employé
    @Operation(summary = "Créer un employé")
    @ApiResponse(responseCode = "201", description = "Employé créé")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EmployeResponseDTO create(@Valid @RequestBody EmployeRequestDTO employe) {
        return employeMapper.toDto(employeService.create(employeMapper.toEntity(employe)));
    }

    // 4. Modifier un employé
    @Operation(summary = "Modifier un employé")
    @ApiResponse(responseCode = "200", description = "Employé modifié")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @ApiResponse(responseCode = "404", description = "Employé introuvable")
    @PutMapping("/{id}")
    public EmployeResponseDTO update(
            @PathVariable Long id,
            @Valid @RequestBody EmployeRequestDTO employe) {

        return employeMapper.toDto(employeService.update(id, employeMapper.toEntity(employe)));
    }

    // 5. Supprimer un employé
    @Operation(summary = "Supprimer un employé")
    @ApiResponse(responseCode = "204", description = "Employé supprimé")
    @ApiResponse(responseCode = "404", description = "Employé introuvable")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable Long id) {
        employeService.deleteById(id);
    }

    // =========================
    // AFFECTATION / DESAFFECTATION
    // ManyToOne
    // =========================

    // 6. Désaffecter un employé de son agence
    @Operation(summary = "Désaffecter un employé de son agence")
    @ApiResponse(responseCode = "200", description = "Employé désaffecté")
    @ApiResponse(responseCode = "404", description = "Employé introuvable")
    @PutMapping("/desaffecter/{idEmploye}")
    public EmployeResponseDTO desaffecterEmploye(
            @PathVariable Long idEmploye) {

        return employeMapper.toDto(employeService.desaffecterEmploye(idEmploye));
    }

    // 7. Affecter un employé à une agence
    @Operation(summary = "Affecter un employé à une agence")
    @ApiResponse(responseCode = "200", description = "Employé affecté à l'agence")
    @ApiResponse(responseCode = "404", description = "Employé ou agence introuvable")
    @PutMapping("/affecter/{idEmploye}/{idAgence}")
    public EmployeResponseDTO affecterEmploye(
            @PathVariable Long idEmploye,
            @PathVariable Long idAgence) {

        return employeMapper.toDto(employeService.affecterEmploye(idEmploye, idAgence));
    }
}