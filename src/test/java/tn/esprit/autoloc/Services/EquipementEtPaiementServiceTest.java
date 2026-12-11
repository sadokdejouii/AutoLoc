package tn.esprit.autoloc.Services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import tn.esprit.autoloc.Entities.Equipement;
import tn.esprit.autoloc.Entities.Paiement;
import tn.esprit.autoloc.Exception.ResourceNotFoundException;
import tn.esprit.autoloc.Repositories.IEquipementRepository;
import tn.esprit.autoloc.Repositories.IPaiementRepository;

/** Tests unitaires d'EquipementServiceImpl (libelle obligatoire) et de PaiementServiceImpl (lecture). */
@ExtendWith(MockitoExtension.class)
class EquipementEtPaiementServiceTest {

    @Mock
    private IEquipementRepository equipementRepository;
    @Mock
    private IPaiementRepository paiementRepository;

    @InjectMocks
    private EquipementServiceImpl equipementService;
    @InjectMocks
    private PaiementServiceImpl paiementService;

    private Equipement equipement(String libelle) {
        Equipement e = new Equipement();
        e.setLibelle(libelle);
        return e;
    }

    @Test
    void equipement_create_valide_et_invalide() {
        Equipement gps = equipement("GPS");
        when(equipementRepository.save(gps)).thenReturn(gps);

        assertThat(equipementService.create(gps)).isSameAs(gps);
        Equipement sansLibelle = equipement(" ");
        assertThatThrownBy(() -> equipementService.create(sansLibelle)).hasMessageContaining("libelle obligatoire");
        Equipement avecId = equipement("Siege bebe");
        avecId.setIdEquipement(3L);
        assertThatThrownBy(() -> equipementService.create(avecId)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void equipement_findAll_update_delete() {
        Equipement existant = equipement("GPS");
        existant.setIdEquipement(1L);
        when(equipementRepository.findAll()).thenReturn(List.of(existant));
        when(equipementRepository.findById(1L)).thenReturn(Optional.of(existant));
        when(equipementRepository.save(existant)).thenReturn(existant);
        when(equipementRepository.existsById(1L)).thenReturn(true);
        when(equipementRepository.existsById(99L)).thenReturn(false);

        assertThat(equipementService.findAll()).hasSize(1);
        assertThat(equipementService.update(1L, equipement("GPS v2")).getLibelle()).isEqualTo("GPS v2");
        equipementService.deleteById(1L);
        verify(equipementRepository).deleteById(1L);
        assertThatThrownBy(() -> equipementService.deleteById(99L)).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void equipement_findById_inexistant_leveResourceNotFound() {
        when(equipementRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> equipementService.findById(99L)).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void paiement_lecture() {
        Paiement paiement = new Paiement();
        when(paiementRepository.findAll()).thenReturn(List.of(paiement));
        when(paiementRepository.findById(1L)).thenReturn(Optional.of(paiement));
        when(paiementRepository.findById(99L)).thenReturn(Optional.empty());

        assertThat(paiementService.findAll()).containsExactly(paiement);
        assertThat(paiementService.findById(1L)).isSameAs(paiement);
        assertThatThrownBy(() -> paiementService.findById(99L)).isInstanceOf(ResourceNotFoundException.class);
    }
}
