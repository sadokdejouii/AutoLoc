package tn.esprit.autoloc.Services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import tn.esprit.autoloc.Entities.Agence;
import tn.esprit.autoloc.Entities.Employe;
import tn.esprit.autoloc.Entities.RoleEmploye;
import tn.esprit.autoloc.Exception.ResourceNotFoundException;
import tn.esprit.autoloc.Repositories.IAgenceRepository;
import tn.esprit.autoloc.Repositories.IEmployeRepository;

/** Tests unitaires d'EmployeServiceImpl : nom et role obligatoires, affectation a une agence. */
@ExtendWith(MockitoExtension.class)
class EmployeServiceImplTest {

    @Mock
    private IEmployeRepository employeRepository;
    @Mock
    private IAgenceRepository agenceRepository;

    @InjectMocks
    private EmployeServiceImpl employeService;

    private Employe employe;

    @BeforeEach
    void setUp() {
        employe = new Employe();
        employe.setNom("Trabelsi");
        employe.setPrenom("Sarra");
        employe.setRole(RoleEmploye.AGENT);
    }

    @Test
    void create_employeValide_estEnregistre() {
        when(employeRepository.save(employe)).thenReturn(employe);

        assertThat(employeService.create(employe)).isSameAs(employe);
    }

    @Test
    void create_sansNom_leveException() {
        employe.setNom(null);

        assertThatThrownBy(() -> employeService.create(employe)).hasMessageContaining("nom obligatoire");
    }

    @Test
    void create_sansRole_leveException() {
        employe.setRole(null);

        assertThatThrownBy(() -> employeService.create(employe)).hasMessageContaining("role obligatoire");
    }

    @Test
    void create_avecIdentifiant_leveException() {
        employe.setIdEmploye(1L);

        assertThatThrownBy(() -> employeService.create(employe)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void findAll_update_et_404() {
        Employe existant = new Employe();
        existant.setIdEmploye(1L);
        when(employeRepository.findAll()).thenReturn(List.of(employe));
        when(employeRepository.findById(1L)).thenReturn(Optional.of(existant));
        when(employeRepository.findById(99L)).thenReturn(Optional.empty());
        when(employeRepository.save(existant)).thenReturn(existant);

        assertThat(employeService.findAll()).containsExactly(employe);
        assertThat(employeService.update(1L, employe).getRole()).isEqualTo(RoleEmploye.AGENT);
        assertThatThrownBy(() -> employeService.findById(99L)).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void deleteById_existant_et_inexistant() {
        when(employeRepository.existsById(1L)).thenReturn(true);
        when(employeRepository.existsById(99L)).thenReturn(false);

        employeService.deleteById(1L);

        verify(employeRepository).deleteById(1L);
        assertThatThrownBy(() -> employeService.deleteById(99L)).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void affecterEmploye_rattacheAgence() {
        Agence agence = new Agence();
        when(employeRepository.findById(1L)).thenReturn(Optional.of(employe));
        when(agenceRepository.findById(2L)).thenReturn(Optional.of(agence));
        when(employeRepository.save(employe)).thenReturn(employe);

        assertThat(employeService.affecterEmploye(1L, 2L).getAgence()).isSameAs(agence);
    }

    @Test
    void affecterEmploye_agenceInexistante_leveResourceNotFound() {
        when(employeRepository.findById(1L)).thenReturn(Optional.of(employe));
        when(agenceRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeService.affecterEmploye(1L, 99L)).hasMessageContaining("Agence");
    }

    @Test
    void desaffecterEmploye_retireAgence() {
        employe.setAgence(new Agence());
        when(employeRepository.findById(1L)).thenReturn(Optional.of(employe));
        when(employeRepository.save(employe)).thenReturn(employe);

        assertThat(employeService.desaffecterEmploye(1L).getAgence()).isNull();
    }
}
