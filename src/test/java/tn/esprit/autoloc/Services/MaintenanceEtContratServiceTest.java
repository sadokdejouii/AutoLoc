package tn.esprit.autoloc.Services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import tn.esprit.autoloc.Entities.Contrat;
import tn.esprit.autoloc.Entities.Maintenance;
import tn.esprit.autoloc.Entities.Paiement;
import tn.esprit.autoloc.Exception.ResourceNotFoundException;
import tn.esprit.autoloc.Repositories.IContratRepository;
import tn.esprit.autoloc.Repositories.IMaintenanceRepository;

/** Tests unitaires de MaintenanceServiceImpl (regle des dates) et de ContratServiceImpl (montant, paiements). */
@ExtendWith(MockitoExtension.class)
class MaintenanceEtContratServiceTest {

    private static final LocalDate DEBUT = LocalDate.of(2026, 12, 1);
    private static final LocalDate FIN = LocalDate.of(2026, 12, 5);

    @Mock
    private IMaintenanceRepository maintenanceRepository;
    @Mock
    private IContratRepository contratRepository;

    @InjectMocks
    private MaintenanceServiceImpl maintenanceService;
    @InjectMocks
    private ContratServiceImpl contratService;

    private Maintenance maintenance(LocalDate debut, LocalDate fin) {
        Maintenance m = new Maintenance();
        m.setDateDebut(debut);
        m.setDateFin(fin);
        m.setDescription("Vidange");
        return m;
    }

    private Contrat contrat(String montant) {
        Contrat c = new Contrat();
        c.setDateSignature(DEBUT);
        c.setMontantTotal(montant == null ? null : new BigDecimal(montant));
        c.setValide(true);
        return c;
    }

    // ===== Maintenance =====

    @Test
    void maintenance_create_datesCoherentes_et_incoherentes() {
        Maintenance ok = maintenance(DEBUT, FIN);
        when(maintenanceRepository.save(ok)).thenReturn(ok);

        assertThat(maintenanceService.create(ok)).isSameAs(ok);
        Maintenance datesInversees = maintenance(FIN, DEBUT);
        assertThatThrownBy(() -> maintenanceService.create(datesInversees))
                .hasMessageContaining("date de fin");
        Maintenance avecId = maintenance(DEBUT, FIN);
        avecId.setIdMaintenance(2L);
        assertThatThrownBy(() -> maintenanceService.create(avecId)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void maintenance_findAll_update_delete_et_404() {
        Maintenance existante = maintenance(null, null);
        existante.setIdMaintenance(1L);
        when(maintenanceRepository.findAll()).thenReturn(List.of(existante));
        when(maintenanceRepository.findById(1L)).thenReturn(Optional.of(existante));
        when(maintenanceRepository.findById(99L)).thenReturn(Optional.empty());
        when(maintenanceRepository.save(existante)).thenReturn(existante);
        when(maintenanceRepository.existsById(1L)).thenReturn(true);
        when(maintenanceRepository.existsById(99L)).thenReturn(false);

        assertThat(maintenanceService.findAll()).hasSize(1);
        assertThat(maintenanceService.update(1L, maintenance(DEBUT, FIN)).getDateFin()).isEqualTo(FIN);
        maintenanceService.deleteById(1L);
        verify(maintenanceRepository).deleteById(1L);
        assertThatThrownBy(() -> maintenanceService.deleteById(99L)).isInstanceOf(ResourceNotFoundException.class);
        assertThatThrownBy(() -> maintenanceService.findById(99L)).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void maintenance_findByDateFinEntre_intervalleValide_et_invalide() {
        when(maintenanceRepository.findByDateFinBetween(DEBUT, FIN)).thenReturn(List.of());

        assertThat(maintenanceService.findByDateFinEntre(DEBUT, FIN)).isEmpty();
        assertThatThrownBy(() -> maintenanceService.findByDateFinEntre(FIN, DEBUT))
                .hasMessageContaining("posterieure");
    }

    // ===== Contrat =====

    @Test
    void contrat_create_rattacheLesPaiementsAuContrat() {
        Contrat contrat = contrat("300");
        Paiement paiement = new Paiement();
        contrat.setPaiements(new ArrayList<>(List.of(paiement)));
        when(contratRepository.save(contrat)).thenReturn(contrat);

        contratService.create(contrat);

        assertThat(paiement.getContrat()).isSameAs(contrat);
    }

    @Test
    void contrat_create_sansPaiements_estEnregistre() {
        Contrat contrat = contrat("300");
        contrat.setPaiements(null);
        when(contratRepository.save(contrat)).thenReturn(contrat);

        assertThat(contratService.create(contrat)).isSameAs(contrat);
    }

    @Test
    void contrat_create_montantInvalide_leveException() {
        // objets construits hors des lambdas : une seule invocation pouvant lever l'exception (regle Sonar S5778)
        Contrat montantNegatif = contrat("-10");
        Contrat sansMontant = contrat(null);
        assertThatThrownBy(() -> contratService.create(montantNegatif)).hasMessageContaining("montantTotal");
        assertThatThrownBy(() -> contratService.create(sansMontant)).isInstanceOf(IllegalArgumentException.class);
        Contrat avecId = contrat("10");
        avecId.setIdContrat(1L);
        assertThatThrownBy(() -> contratService.create(avecId)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void contrat_findAll_update_delete_et_404() {
        Contrat existant = contrat("100");
        existant.setIdContrat(1L);
        when(contratRepository.findAll()).thenReturn(List.of(existant));
        when(contratRepository.findById(1L)).thenReturn(Optional.of(existant));
        when(contratRepository.findById(99L)).thenReturn(Optional.empty());
        when(contratRepository.save(existant)).thenReturn(existant);
        when(contratRepository.existsById(1L)).thenReturn(true);
        when(contratRepository.existsById(99L)).thenReturn(false);

        assertThat(contratService.findAll()).hasSize(1);
        assertThat(contratService.update(1L, contrat("250")).getMontantTotal()).isEqualByComparingTo("250");
        contratService.deleteById(1L);
        verify(contratRepository).deleteById(1L);
        assertThatThrownBy(() -> contratService.deleteById(99L)).isInstanceOf(ResourceNotFoundException.class);
        assertThatThrownBy(() -> contratService.findById(99L)).isInstanceOf(ResourceNotFoundException.class);
    }
}
