package tn.esprit.autoloc.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import tn.esprit.autoloc.DTO.ClientRequestDTO;
import tn.esprit.autoloc.DTO.ClientResponseDTO;
import tn.esprit.autoloc.DTO.NombreReservationsParClientDTO;
import tn.esprit.autoloc.Mappers.ClientMapper;
import tn.esprit.autoloc.Services.IClientService;
import java.util.List;

@Tag(name = "Clients", description = "Gestion des clients AutoLoc")
@RestController
@RequestMapping("/clients")
@RequiredArgsConstructor
public class ClientController {
    private final IClientService service;
    private final ClientMapper mapper;

    @Operation(summary = "Lister tous les clients")
    @ApiResponse(responseCode = "200", description = "Liste récupérée")
    @GetMapping
    public List<ClientResponseDTO> findAll() { return mapper.toDtoList(service.findAll()); }

    @Operation(summary = "Consulter par identifiant")
    @ApiResponse(responseCode = "200", description = "Élément trouvé")
    @ApiResponse(responseCode = "404", description = "Élément introuvable")
    @GetMapping("/{id}")
    public ClientResponseDTO findById(@PathVariable Long id) { return mapper.toDto(service.findById(id)); }

    @Operation(summary = "Créer")
    @ApiResponse(responseCode = "201", description = "Élément créé")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClientResponseDTO create(@Valid @RequestBody ClientRequestDTO body) { return mapper.toDto(service.create(mapper.toEntity(body))); }

    @Operation(summary = "Modifier")
    @ApiResponse(responseCode = "200", description = "Élément modifié")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @ApiResponse(responseCode = "404", description = "Élément introuvable")
    @PutMapping("/{id}")
    public ClientResponseDTO update(@PathVariable Long id, @Valid @RequestBody ClientRequestDTO body) { return mapper.toDto(service.update(id, mapper.toEntity(body))); }

    @Operation(summary = "Supprimer")
    @ApiResponse(responseCode = "204", description = "Élément supprimé")
    @ApiResponse(responseCode = "404", description = "Élément introuvable")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable Long id) { service.deleteById(id); }

    // =========================
    // JPQL
    // =========================

    // JPQL 4 : nombre de reservations de chaque client
    @Operation(summary = "JPQL 4 : nombre de réservations effectuées par chaque client (countReservationsByClient)")
    @ApiResponse(responseCode = "200", description = "Une ligne par client, y compris les clients sans réservation (0)")
    @GetMapping("/stats/nombre-reservations")
    public List<NombreReservationsParClientDTO> countReservationsByClient() {
        // chaque ligne contient : identifiant du client, nom, prenom, nombre de reservations
        return service.countReservationsByClient().stream()
                .map(ligne -> new NombreReservationsParClientDTO(
                        (Long) ligne[0], (String) ligne[1], (String) ligne[2], (Long) ligne[3]))
                .toList();
    }
}
