package tn.esprit.autoloc.RestController;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import tn.esprit.autoloc.Entities.Reservation;
import tn.esprit.autoloc.Services.IReservationService;
import java.util.List;

@Tag(name = "Reservations", description = "Gestion des reservations AutoLoc")
@RestController
@RequestMapping("/reservations")
@RequiredArgsConstructor
public class ReservationController {
    private final IReservationService service;

    @Operation(summary = "Lister tous les reservations")
    @ApiResponse(responseCode = "200", description = "Liste récupérée")
    @GetMapping
    public List<Reservation> findAll() { return service.findAll(); }

    @Operation(summary = "Consulter par identifiant")
    @ApiResponse(responseCode = "200", description = "Élément trouvé")
    @ApiResponse(responseCode = "404", description = "Élément introuvable")
    @GetMapping("/{id}")
    public Reservation findById(@PathVariable Long id) { return service.findById(id); }

    @Operation(summary = "Créer")
    @ApiResponse(responseCode = "201", description = "Élément créé")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Reservation create(@RequestBody Reservation body) { return service.create(body); }

    @Operation(summary = "Modifier")
    @ApiResponse(responseCode = "200", description = "Élément modifié")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @ApiResponse(responseCode = "404", description = "Élément introuvable")
    @PutMapping("/{id}")
    public Reservation update(@PathVariable Long id, @RequestBody Reservation body) { return service.update(id, body); }

    @Operation(summary = "Supprimer")
    @ApiResponse(responseCode = "204", description = "Élément supprimé")
    @ApiResponse(responseCode = "404", description = "Élément introuvable")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable Long id) { service.deleteById(id); }
}
