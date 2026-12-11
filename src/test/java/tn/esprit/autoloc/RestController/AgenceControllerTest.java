package tn.esprit.autoloc.RestController;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import tn.esprit.autoloc.Entities.Agence;
import tn.esprit.autoloc.Exception.ResourceNotFoundException;
import tn.esprit.autoloc.Mappers.AgenceMapperImpl;
import tn.esprit.autoloc.Services.IAgenceService;

/**
 * Test du controleur Agence avec MockMvc (sans serveur ni base de donnees).
 * Verifie les routes, les codes HTTP, la validation @Valid et le format d'erreur du GlobalExceptionHandler.
 */
@ExtendWith(MockitoExtension.class)
class AgenceControllerTest {

    @Mock
    private IAgenceService agenceService;

    private MockMvc mockMvc;

    private static final String AGENCE_JSON = """
            {"nom":"AutoLoc Tunis","ville":"Tunis","adresse":"Avenue Habib Bourguiba","telephone":"71000000"}
            """;

    @BeforeEach
    void setUp() {
        AgenceController controller = new AgenceController(agenceService, new AgenceMapperImpl());
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private Agence agence(long id) {
        Agence a = new Agence();
        a.setIdAgence(id);
        a.setNom("AutoLoc Tunis");
        a.setVille("Tunis");
        return a;
    }

    @Test
    void get_agences_renvoie200EtLaListe() throws Exception {
        when(agenceService.findAll()).thenReturn(List.of(agence(1L)));

        mockMvc.perform(get("/agences"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nom").value("AutoLoc Tunis"));
    }

    @Test
    void get_agenceInexistante_renvoie404AuFormatCommun() throws Exception {
        when(agenceService.findById(99L)).thenThrow(new ResourceNotFoundException("Agence", 99L));

        mockMvc.perform(get("/agences/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.statut").value(404))
                .andExpect(jsonPath("$.message").value("Agence introuvable avec l'identifiant 99"))
                .andExpect(jsonPath("$.horodatage").exists());
    }

    @Test
    void post_agenceValide_renvoie201() throws Exception {
        when(agenceService.create(any(Agence.class))).thenReturn(agence(1L));

        mockMvc.perform(post("/agences").contentType(MediaType.APPLICATION_JSON).content(AGENCE_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idAgence").value(1));
    }

    @Test
    void post_agenceInvalide_renvoie400AvecLesErreurs() throws Exception {
        String invalide = """
                {"nom":"","ville":"Tunis","telephone":"12"}
                """;

        mockMvc.perform(post("/agences").contentType(MediaType.APPLICATION_JSON).content(invalide))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Données invalides"))
                .andExpect(jsonPath("$.erreurs.nom").exists())
                .andExpect(jsonPath("$.erreurs.telephone").exists());
    }

    @Test
    void post_jsonIllisible_renvoie400() throws Exception {
        mockMvc.perform(post("/agences").contentType(MediaType.APPLICATION_JSON).content("{nom:"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statut").value(400));
    }

    @Test
    void put_regleMetierNonRespectee_renvoie400() throws Exception {
        when(agenceService.update(any(Long.class), any(Agence.class)))
                .thenThrow(new IllegalArgumentException("Agence : nom obligatoire"));

        mockMvc.perform(put("/agences/1").contentType(MediaType.APPLICATION_JSON).content(AGENCE_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Agence : nom obligatoire"));
    }

    @Test
    void delete_agence_renvoie204() throws Exception {
        mockMvc.perform(delete("/agences/1")).andExpect(status().isNoContent());

        verify(agenceService).deleteById(1L);
    }

    @Test
    void recherche_parametreManquant_renvoie400() throws Exception {
        mockMvc.perform(get("/agences/recherche/ville"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Paramètre obligatoire manquant : ville"));
    }

    @Test
    void recherche_et_statistiques_renvoient200() throws Exception {
        when(agenceService.findByVille("Tunis")).thenReturn(List.of(agence(1L)));
        when(agenceService.findByNomSeTerminantPar("Tunis")).thenReturn(List.of(agence(1L)));
        when(agenceService.countVehiculesByAgence())
                .thenReturn(List.<Object[]>of(new Object[] {1L, "AutoLoc Tunis", 3L}));

        mockMvc.perform(get("/agences/recherche/ville").param("ville", "Tunis")).andExpect(status().isOk());
        mockMvc.perform(get("/agences/recherche/nom-termine-par").param("chaine", "Tunis")).andExpect(status().isOk());
        mockMvc.perform(get("/agences/stats/nombre-vehicules"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombreVehicules").value(3));
    }
}
