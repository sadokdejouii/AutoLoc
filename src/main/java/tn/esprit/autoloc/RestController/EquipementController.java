package tn.esprit.autoloc.RestController;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import tn.esprit.autoloc.Entities.Equipement;
import tn.esprit.autoloc.Services.IEquipementService;
import java.util.List;

@Tag(name = "Equipements", description = "Gestion des equipements AutoLoc")
@RestController
@RequestMapping("/equipements")
@RequiredArgsConstructor
public class EquipementController {
    private final IEquipementService service;

    @Operation(summary = "Lister tous les equipements")
    @ApiResponse(responseCode = "200", description = "Liste récupérée")
    @GetMapping
    public List<Equipement> findAll() { return service.findAll(); }

    @Operation(summary = "Consulter par identifiant")
    @ApiResponse(responseCode = "200", description = "Élément trouvé")
    @ApiResponse(responseCode = "404", description = "Élément introuvable")
    @GetMapping("/{id}")
    public Equipement findById(@PathVariable Long id) { return service.findById(id); }

    @Operation(summary = "Créer")
    @ApiResponse(responseCode = "201", description = "Élément créé")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Equipement create(@RequestBody Equipement body) { return service.create(body); }

    @Operation(summary = "Modifier")
    @ApiResponse(responseCode = "200", description = "Élément modifié")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @ApiResponse(responseCode = "404", description = "Élément introuvable")
    @PutMapping("/{id}")
    public Equipement update(@PathVariable Long id, @RequestBody Equipement body) { return service.update(id, body); }

    @Operation(summary = "Supprimer")
    @ApiResponse(responseCode = "204", description = "Élément supprimé")
    @ApiResponse(responseCode = "404", description = "Élément introuvable")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable Long id) { service.deleteById(id); }
}
