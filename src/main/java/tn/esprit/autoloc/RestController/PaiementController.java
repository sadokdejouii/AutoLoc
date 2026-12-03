package tn.esprit.autoloc.RestController;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

import tn.esprit.autoloc.DTO.PaiementResponseDTO;
import tn.esprit.autoloc.Mappers.PaiementMapper;
import tn.esprit.autoloc.Services.IPaiementService;

import java.util.List;

@Tag(
        name = "Paiements",
        description = "Consultation des paiements des contrats AutoLoc"
)
@RestController
@RequestMapping("/paiements")
@RequiredArgsConstructor
public class PaiementController {

    private final IPaiementService paiementService;
    private final PaiementMapper paiementMapper;

    // 1. Lister tous les paiements
    @Operation(summary = "Lister tous les paiements")
    @ApiResponse(
            responseCode = "200",
            description = "Liste des paiements récupérée"
    )
    @GetMapping
    public List<PaiementResponseDTO> findAll() {
        return paiementMapper.toDtoList(paiementService.findAll());
    }

    // 2. Consulter un paiement par identifiant
    @Operation(summary = "Consulter un paiement par son identifiant")
    @ApiResponse(
            responseCode = "200",
            description = "Paiement trouvé"
    )
    @ApiResponse(
            responseCode = "404",
            description = "Paiement introuvable"
    )
    @GetMapping("/{id}")
    public PaiementResponseDTO findById(@PathVariable Long id) {
        return paiementMapper.toDto(paiementService.findById(id));
    }
}
