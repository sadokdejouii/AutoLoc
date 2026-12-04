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
import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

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

    // =========================
    // KEYWORDS SPRING DATA JPA
    // =========================

    // Partie V - Scenario 14 : findByDateDebutAfter
    @Operation(summary = "Keywords - S14 (Partie V) : réservations dont la date de début est postérieure à une date (findByDateDebutAfter)")
    @ApiResponse(responseCode = "200", description = "Liste des réservations qui commencent après la date (format yyyy-MM-dd)")
    @GetMapping("/recherche/date-debut-apres")
    public List<ReservationResponseDTO> findByDateDebutApres(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return mapper.toDtoList(service.findByDateDebutApres(date));
    }

    // Partie V - Scenario 15 : findByDateFinBefore
    @Operation(summary = "Keywords - S15 (Partie V) : réservations dont la date de fin est antérieure à une date (findByDateFinBefore)")
    @ApiResponse(responseCode = "200", description = "Liste des réservations qui se terminent avant la date (format yyyy-MM-dd)")
    @GetMapping("/recherche/date-fin-avant")
    public List<ReservationResponseDTO> findByDateFinAvant(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return mapper.toDtoList(service.findByDateFinAvant(date));
    }

    // =========================
    // JPQL
    // =========================

    // JPQL 2 : reservations d'un client donne
    @Operation(summary = "JPQL 2 : réservations effectuées par un client (getReservationsByClient)")
    @ApiResponse(responseCode = "200", description = "Liste des réservations du client (vide si aucune)")
    @ApiResponse(responseCode = "404", description = "Client introuvable")
    @GetMapping("/client/{idClient}")
    public List<ReservationResponseDTO> getReservationsByClient(@PathVariable Long idClient) {
        return mapper.toDtoList(service.getReservationsByClient(idClient));
    }
}
