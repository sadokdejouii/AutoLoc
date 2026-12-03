package tn.esprit.autoloc.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

import tn.esprit.autoloc.DTO.ContratRequestDTO;
import tn.esprit.autoloc.DTO.ContratResponseDTO;
import tn.esprit.autoloc.Mappers.ContratMapper;
import tn.esprit.autoloc.Services.IContratService;

import java.util.List;

@Tag(
        name = "Contrats",
        description = "Gestion des contrats de location AutoLoc"
)
@RestController
@RequestMapping("/contrats")
@RequiredArgsConstructor
public class ContratController {

    private final IContratService contratService;
    private final ContratMapper contratMapper;

    // 1. Lister tous les contrats
    @Operation(summary = "Lister tous les contrats")
    @ApiResponse(
            responseCode = "200",
            description = "Liste des contrats récupérée"
    )
    @GetMapping
    public List<ContratResponseDTO> findAll() {
        return contratMapper.toDtoList(contratService.findAll());
    }

    // 2. Consulter un contrat par son identifiant
    @Operation(summary = "Consulter un contrat par son identifiant")
    @ApiResponse(
            responseCode = "200",
            description = "Contrat trouvé"
    )
    @ApiResponse(
            responseCode = "404",
            description = "Contrat introuvable"
    )
    @GetMapping("/{id}")
    public ContratResponseDTO findById(@PathVariable Long id) {
        return contratMapper.toDto(contratService.findById(id));
    }

    // 3. Créer un nouveau contrat
    @Operation(summary = "Créer un nouveau contrat")
    @ApiResponse(
            responseCode = "201",
            description = "Contrat créé"
    )
    @ApiResponse(
            responseCode = "400",
            description = "Données invalides"
    )
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ContratResponseDTO create(@Valid @RequestBody ContratRequestDTO contrat) {
        return contratMapper.toDto(contratService.create(contratMapper.toEntity(contrat)));
    }

    // 4. Modifier un contrat existant
    @Operation(summary = "Modifier un contrat existant")
    @ApiResponse(
            responseCode = "200",
            description = "Contrat modifié"
    )
    @ApiResponse(
            responseCode = "400",
            description = "Données invalides"
    )
    @ApiResponse(
            responseCode = "404",
            description = "Contrat introuvable"
    )
    @PutMapping("/{id}")
    public ContratResponseDTO update(
            @PathVariable Long id,
            @Valid @RequestBody ContratRequestDTO contrat) {

        return contratMapper.toDto(contratService.update(id, contratMapper.toEntity(contrat)));
    }

    // 5. Supprimer un contrat
    @Operation(summary = "Supprimer un contrat")
    @ApiResponse(
            responseCode = "204",
            description = "Contrat supprimé"
    )
    @ApiResponse(
            responseCode = "404",
            description = "Contrat introuvable"
    )
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable Long id) {
        contratService.deleteById(id);
    }
}
