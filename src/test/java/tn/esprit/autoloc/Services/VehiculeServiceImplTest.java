package tn.esprit.autoloc.Services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.ArrayList;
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
import tn.esprit.autoloc.Entities.CategorieVehicule;
import tn.esprit.autoloc.Entities.Equipement;
import tn.esprit.autoloc.Entities.StatutVehicule;
import tn.esprit.autoloc.Entities.Vehicule;
import tn.esprit.autoloc.Exception.ResourceNotFoundException;
import tn.esprit.autoloc.Repositories.IAgenceRepository;
import tn.esprit.autoloc.Repositories.IEquipementRepository;
import tn.esprit.autoloc.Repositories.IVehiculeRepository;

/**
 * Tests unitaires de VehiculeServiceImpl (chapitre Qualite : couverture des tests).
 * Les repositories sont simules avec Mockito : aucune base de donnees n'est necessaire.
 * Chaque test couvre un scenario (un chemin d'execution) de la methode testee.
 */
@ExtendWith(MockitoExtension.class)
class VehiculeServiceImplTest {

    @Mock
    private IVehiculeRepository vehiculeRepository;
    @Mock
    private IAgenceRepository agenceRepository;
    @Mock
    private IEquipementRepository equipementRepository;

    @InjectMocks
    private VehiculeServiceImpl vehiculeService;

    private Vehicule vehicule;

    @BeforeEach
    void setUp() {
        vehicule = new Vehicule();
        vehicule.setImmatriculation("101TU1001");
        vehicule.setMarque("Peugeot");
        vehicule.setModel("208");
        vehicule.setCategorie(CategorieVehicule.CITADINE);
        vehicule.setTarifJournalier(new BigDecimal("45"));
        vehicule.setStatut(StatutVehicule.DISPONIBLE);
    }

    private Equipement equipement(long id) {
        Equipement e = new Equipement();
        e.setIdEquipement(id);
        return e;
    }

    // ===== create =====

    @Test
    @DisplayName("create : un vehicule valide est enregistre")
    void create_vehiculeValide_estEnregistre() {
        when(vehiculeRepository.save(vehicule)).thenReturn(vehicule);

        Vehicule resultat = vehiculeService.create(vehicule);

        assertThat(resultat).isSameAs(vehicule);
        verify(vehiculeRepository).save(vehicule);
    }

    @Test
    @DisplayName("create : refuse un vehicule qui a deja un identifiant")
    void create_avecIdentifiant_leveException() {
        vehicule.setIdVehicule(5L);

        assertThatThrownBy(() -> vehiculeService.create(vehicule))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("identifiant deja renseigne");
        verify(vehiculeRepository, never()).save(any());
    }

    @Test
    @DisplayName("create : refuse un tarif negatif")
    void create_tarifNegatif_leveException() {
        vehicule.setTarifJournalier(new BigDecimal("-1"));

        assertThatThrownBy(() -> vehiculeService.create(vehicule))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("tarifJournalier");
    }

    @Test
    @DisplayName("create : refuse un tarif absent")
    void create_tarifNull_leveException() {
        vehicule.setTarifJournalier(null);

        assertThatThrownBy(() -> vehiculeService.create(vehicule))
                .isInstanceOf(IllegalArgumentException.class);
    }

    // ===== findById / findAll =====

    @Test
    @DisplayName("findById : renvoie le vehicule s'il existe")
    void findById_existant_renvoieVehicule() {
        when(vehiculeRepository.findById(1L)).thenReturn(Optional.of(vehicule));

        assertThat(vehiculeService.findById(1L)).isSameAs(vehicule);
    }

    @Test
    @DisplayName("findById : 404 si le vehicule n'existe pas")
    void findById_inexistant_leveResourceNotFound() {
        when(vehiculeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> vehiculeService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("findAll : renvoie tous les vehicules")
    void findAll_renvoieLaListe() {
        when(vehiculeRepository.findAll()).thenReturn(List.of(vehicule));

        assertThat(vehiculeService.findAll()).containsExactly(vehicule);
    }

    // ===== update / delete =====

    @Test
    @DisplayName("update : copie les nouveaux champs dans le vehicule existant")
    void update_existant_metAJourLesChamps() {
        Vehicule existant = new Vehicule();
        existant.setIdVehicule(1L);
        when(vehiculeRepository.findById(1L)).thenReturn(Optional.of(existant));
        when(vehiculeRepository.save(existant)).thenReturn(existant);

        Vehicule resultat = vehiculeService.update(1L, vehicule);

        assertThat(resultat.getIdVehicule()).isEqualTo(1L);
        assertThat(resultat.getMarque()).isEqualTo("Peugeot");
        assertThat(resultat.getTarifJournalier()).isEqualByComparingTo("45");
        assertThat(resultat.getStatut()).isEqualTo(StatutVehicule.DISPONIBLE);
    }

    @Test
    @DisplayName("deleteById : supprime un vehicule existant")
    void deleteById_existant_supprime() {
        when(vehiculeRepository.existsById(1L)).thenReturn(true);

        vehiculeService.deleteById(1L);

        verify(vehiculeRepository).deleteById(1L);
    }

    @Test
    @DisplayName("deleteById : 404 si le vehicule n'existe pas")
    void deleteById_inexistant_leveResourceNotFound() {
        when(vehiculeRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> vehiculeService.deleteById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(vehiculeRepository, never()).deleteById(any());
    }

    // ===== affectations =====

    @Test
    @DisplayName("affecterVehicule : rattache le vehicule a l'agence")
    void affecterVehicule_rattacheAgence() {
        Agence agence = new Agence();
        agence.setIdAgence(2L);
        when(vehiculeRepository.findById(1L)).thenReturn(Optional.of(vehicule));
        when(agenceRepository.findById(2L)).thenReturn(Optional.of(agence));
        when(vehiculeRepository.save(vehicule)).thenReturn(vehicule);

        Vehicule resultat = vehiculeService.affecterVehicule(1L, 2L);

        assertThat(resultat.getAgence()).isSameAs(agence);
    }

    @Test
    @DisplayName("affecterVehicule : 404 si l'agence n'existe pas")
    void affecterVehicule_agenceInexistante_leveResourceNotFound() {
        when(vehiculeRepository.findById(1L)).thenReturn(Optional.of(vehicule));
        when(agenceRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> vehiculeService.affecterVehicule(1L, 99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Agence");
    }

    @Test
    @DisplayName("affecterEquipement : ajoute un equipement pas encore affecte")
    void affecterEquipement_nouveau_estAjoute() {
        when(vehiculeRepository.findById(1L)).thenReturn(Optional.of(vehicule));
        when(equipementRepository.findById(7L)).thenReturn(Optional.of(equipement(7L)));
        when(vehiculeRepository.save(vehicule)).thenReturn(vehicule);

        Vehicule resultat = vehiculeService.affecterEquipement(1L, 7L);

        assertThat(resultat.getEquipements()).hasSize(1);
    }

    @Test
    @DisplayName("affecterEquipement : n'ajoute pas deux fois le meme equipement")
    void affecterEquipement_dejaAffecte_pasDeDoublon() {
        vehicule.setEquipements(new ArrayList<>(List.of(equipement(7L))));
        when(vehiculeRepository.findById(1L)).thenReturn(Optional.of(vehicule));
        when(equipementRepository.findById(7L)).thenReturn(Optional.of(equipement(7L)));
        when(vehiculeRepository.save(vehicule)).thenReturn(vehicule);

        Vehicule resultat = vehiculeService.affecterEquipement(1L, 7L);

        assertThat(resultat.getEquipements()).hasSize(1);
    }

    @Test
    @DisplayName("desaffecterEquipement : retire l'equipement du vehicule")
    void desaffecterEquipement_retireEquipement() {
        vehicule.setEquipements(new ArrayList<>(List.of(equipement(7L), equipement(8L))));
        when(vehiculeRepository.findById(1L)).thenReturn(Optional.of(vehicule));
        when(equipementRepository.findById(7L)).thenReturn(Optional.of(equipement(7L)));
        when(vehiculeRepository.save(vehicule)).thenReturn(vehicule);

        Vehicule resultat = vehiculeService.desaffecterEquipement(1L, 7L);

        assertThat(resultat.getEquipements()).extracting(Equipement::getIdEquipement).containsExactly(8L);
    }

    @Test
    @DisplayName("desaffecterEquipement : 404 si l'equipement n'existe pas")
    void desaffecterEquipement_equipementInexistant_leveResourceNotFound() {
        when(vehiculeRepository.findById(1L)).thenReturn(Optional.of(vehicule));
        when(equipementRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> vehiculeService.desaffecterEquipement(1L, 99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Equipement");
    }

    // ===== keywords et JPQL =====

    @Test
    @DisplayName("findDisponibles : interroge le repository avec le statut DISPONIBLE")
    void findDisponibles_utiliseLeStatutDisponible() {
        when(vehiculeRepository.findByStatut(StatutVehicule.DISPONIBLE)).thenReturn(List.of(vehicule));

        assertThat(vehiculeService.findDisponibles()).containsExactly(vehicule);
    }

    @Test
    @DisplayName("findDisponiblesByMarque : combine la marque et le statut DISPONIBLE")
    void findDisponiblesByMarque_combineMarqueEtStatut() {
        when(vehiculeRepository.findByMarqueAndStatut("Peugeot", StatutVehicule.DISPONIBLE))
                .thenReturn(List.of(vehicule));

        assertThat(vehiculeService.findDisponiblesByMarque("Peugeot")).containsExactly(vehicule);
    }

    @Test
    @DisplayName("Keywords : chaque recherche delegue au bon repository")
    void keywords_delegueAuRepository() {
        BigDecimal tarif = new BigDecimal("50");
        List<Vehicule> liste = List.of(vehicule);
        when(vehiculeRepository.findByMarque("Peugeot")).thenReturn(liste);
        when(vehiculeRepository.findByCategorie(CategorieVehicule.SUV)).thenReturn(liste);
        when(vehiculeRepository.findByMarqueContaining("eug")).thenReturn(liste);
        when(vehiculeRepository.findByModelStartingWith("20")).thenReturn(liste);
        when(vehiculeRepository.findByTarifJournalierGreaterThan(tarif)).thenReturn(liste);
        when(vehiculeRepository.findByTarifJournalierLessThan(tarif)).thenReturn(liste);
        when(vehiculeRepository.findByTarifJournalierGreaterThanEqual(tarif)).thenReturn(liste);
        when(vehiculeRepository.findByCategorieOrCategorie(CategorieVehicule.SUV, CategorieVehicule.CITADINE)).thenReturn(liste);
        when(vehiculeRepository.findByMarqueAndTarifJournalierLessThan("Peugeot", tarif)).thenReturn(liste);
        when(vehiculeRepository.findByStatutOrderByTarifJournalierAsc(StatutVehicule.DISPONIBLE)).thenReturn(liste);
        when(vehiculeRepository.findAllByOrderByTarifJournalierDesc()).thenReturn(liste);

        assertThat(vehiculeService.findByMarque("Peugeot")).isEqualTo(liste);
        assertThat(vehiculeService.findByCategorie(CategorieVehicule.SUV)).isEqualTo(liste);
        assertThat(vehiculeService.findByMarqueContenant("eug")).isEqualTo(liste);
        assertThat(vehiculeService.findByModeleCommencantPar("20")).isEqualTo(liste);
        assertThat(vehiculeService.findByTarifSuperieurA(tarif)).isEqualTo(liste);
        assertThat(vehiculeService.findByTarifInferieurA(tarif)).isEqualTo(liste);
        assertThat(vehiculeService.findByTarifSuperieurOuEgalA(tarif)).isEqualTo(liste);
        assertThat(vehiculeService.findByCategorieOu(CategorieVehicule.SUV, CategorieVehicule.CITADINE)).isEqualTo(liste);
        assertThat(vehiculeService.findByMarqueEtTarifInferieurA("Peugeot", tarif)).isEqualTo(liste);
        assertThat(vehiculeService.findDisponiblesTriesParTarif()).isEqualTo(liste);
        assertThat(vehiculeService.findAllTriesParTarifDecroissant()).isEqualTo(liste);
    }

    @Test
    @DisplayName("getVehiculesByAgence : renvoie les vehicules d'une agence existante")
    void getVehiculesByAgence_agenceExistante() {
        when(agenceRepository.existsById(1L)).thenReturn(true);
        when(vehiculeRepository.getVehiculesByAgence(1L)).thenReturn(List.of(vehicule));

        assertThat(vehiculeService.getVehiculesByAgence(1L)).containsExactly(vehicule);
    }

    @Test
    @DisplayName("getVehiculesByAgence : 404 si l'agence n'existe pas")
    void getVehiculesByAgence_agenceInexistante_leveResourceNotFound() {
        when(agenceRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> vehiculeService.getVehiculesByAgence(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("count : compte en base (SELECT COUNT) sans charger les entites")
    void count_delegueAuRepository() {
        when(vehiculeRepository.count()).thenReturn(3L);

        assertThat(vehiculeService.count()).isEqualTo(3L);
    }
}
