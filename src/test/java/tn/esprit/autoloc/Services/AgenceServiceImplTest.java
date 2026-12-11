package tn.esprit.autoloc.Services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import tn.esprit.autoloc.Entities.Agence;
import tn.esprit.autoloc.Exception.ResourceNotFoundException;
import tn.esprit.autoloc.Repositories.IAgenceRepository;

/**
 * Tests unitaires d'AgenceServiceImpl : un test par scenario (nom obligatoire, 404, keywords, JPQL).
 */
@ExtendWith(MockitoExtension.class)
class AgenceServiceImplTest {

    @Mock
    private IAgenceRepository agenceRepository;

    @InjectMocks
    private AgenceServiceImpl agenceService;

    private Agence agence;

    @BeforeEach
    void setUp() {
        agence = new Agence();
        agence.setNom("AutoLoc Tunis");
        agence.setVille("Tunis");
        agence.setAdresse("Avenue Habib Bourguiba");
        agence.setTelephone("71000000");
    }

    @Test
    @DisplayName("create : une agence avec un nom est enregistree")
    void create_agenceValide_estEnregistree() {
        when(agenceRepository.save(agence)).thenReturn(agence);

        assertThat(agenceService.create(agence)).isSameAs(agence);
    }

    @Test
    @DisplayName("create : refuse une agence sans nom")
    void create_nomVide_leveException() {
        agence.setNom("  ");

        assertThatThrownBy(() -> agenceService.create(agence))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("nom obligatoire");
        verify(agenceRepository, never()).save(any());
    }

    @Test
    @DisplayName("create : refuse une agence avec un nom absent")
    void create_nomNull_leveException() {
        agence.setNom(null);

        assertThatThrownBy(() -> agenceService.create(agence))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("create : refuse une agence qui a deja un identifiant")
    void create_avecIdentifiant_leveException() {
        agence.setIdAgence(4L);

        assertThatThrownBy(() -> agenceService.create(agence))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("findById : renvoie l'agence si elle existe, sinon 404")
    void findById_existante_et_inexistante() {
        when(agenceRepository.findById(1L)).thenReturn(Optional.of(agence));
        when(agenceRepository.findById(99L)).thenReturn(Optional.empty());

        assertThat(agenceService.findById(1L)).isSameAs(agence);
        assertThatThrownBy(() -> agenceService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Agence introuvable avec l'identifiant 99");
    }

    @Test
    @DisplayName("findAll : renvoie toutes les agences")
    void findAll_renvoieLaListe() {
        when(agenceRepository.findAll()).thenReturn(List.of(agence));

        assertThat(agenceService.findAll()).containsExactly(agence);
    }

    @Test
    @DisplayName("update : met a jour les champs de l'agence existante")
    void update_existante_metAJour() {
        Agence existante = new Agence();
        existante.setIdAgence(1L);
        when(agenceRepository.findById(1L)).thenReturn(Optional.of(existante));
        when(agenceRepository.save(existante)).thenReturn(existante);

        Agence resultat = agenceService.update(1L, agence);

        assertThat(resultat.getNom()).isEqualTo("AutoLoc Tunis");
        assertThat(resultat.getVille()).isEqualTo("Tunis");
        assertThat(resultat.getIdAgence()).isEqualTo(1L);
    }

    @Test
    @DisplayName("deleteById : supprime une agence existante, 404 sinon")
    void deleteById_existante_et_inexistante() {
        when(agenceRepository.existsById(1L)).thenReturn(true);
        when(agenceRepository.existsById(99L)).thenReturn(false);

        agenceService.deleteById(1L);

        verify(agenceRepository).deleteById(1L);
        assertThatThrownBy(() -> agenceService.deleteById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("Keywords et JPQL : delegation au repository")
    void keywordsEtJpql_delegueAuRepository() {
        List<Object[]> stats = List.<Object[]>of(new Object[] {1L, "AutoLoc Tunis", 3L});
        when(agenceRepository.findByVille("Tunis")).thenReturn(List.of(agence));
        when(agenceRepository.findByNomEndingWith("Tunis")).thenReturn(List.of(agence));
        when(agenceRepository.countVehiculesByAgence()).thenReturn(stats);

        assertThat(agenceService.findByVille("Tunis")).containsExactly(agence);
        assertThat(agenceService.findByNomSeTerminantPar("Tunis")).containsExactly(agence);
        assertThat(agenceService.countVehiculesByAgence()).isSameAs(stats);
    }
}
