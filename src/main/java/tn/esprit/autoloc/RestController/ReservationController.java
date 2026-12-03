package tn.esprit.autoloc.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import tn.esprit.autoloc.DTO.ReservationRequestDTO;
import tn.esprit.autoloc.DTO.ReservationResponseDTO;
import tn.esprit.autoloc.Mappers.ReservationMapper;
import tn.esprit.autoloc.Services.IReservationService;
import java.util.List;

@Tag(name = "Reservations", description = "Gestion des reservations AutoLoc")
@RestController
@RequestMapping("/reservations")
@RequiredArgsConstructor
public class ReservationController {
    private final IReservationService service;
    private final ReservationMapper mapper;

    @Operation(summary = "Lister tous les reservations")
    @ApiResponse(responseCode = "200", description = "Liste récupérée")
    @GetMapping
    public List<ReservationResponseDTO> findAll() { return mapper.toDtoList(service.findAll()); }

    @Operation(summary = "Consulter par identifiant")
    @ApiResponse(responseCode = "200", description = "Élément trouvé")
    @ApiResponse(responseCode = "404", description = "Élément introuvable")
    @GetMapping("/{id}")
    public ReservationResponseDTO findById(@PathVariable Long id) { return mapper.toDto(service.findById(id)); }

    @Operation(summary = "Créer")
    @ApiResponse(responseCode = "201", description = "Élément créé")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponseDTO create(@Valid @RequestBody ReservationRequestDTO body) { return mapper.toDto(service.create(mapper.toEntity(body))); }

    @Operation(summary = "Modifier")
    @ApiResponse(responseCode = "200", description = "Élément modifié")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @ApiResponse(responseCode = "404", description = "Élément introuvable")
    @PutMapping("/{id}")
    public ReservationResponseDTO update(@PathVariable Long id, @Valid @RequestBody ReservationRequestDTO body) { return mapper.toDto(service.update(id, mapper.toEntity(body))); }

    @Operation(summary = "Supprimer")
    @ApiResponse(responseCode = "204", description = "Élément supprimé")
    @ApiResponse(responseCode = "404", description = "Élément introuvable")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable Long id) { service.deleteById(id); }
}
