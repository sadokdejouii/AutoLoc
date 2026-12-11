package tn.esprit.autoloc.Services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import tn.esprit.autoloc.Entities.Reservation;
import tn.esprit.autoloc.Entities.StatutReservation;
import tn.esprit.autoloc.Exception.ResourceNotFoundException;
import tn.esprit.autoloc.Repositories.IClientRepository;
import tn.esprit.autoloc.Repositories.IReservationRepository;

/**
 * Tests unitaires de ReservationServiceImpl : un test par scenario de la regle sur les dates.
 */
@ExtendWith(MockitoExtension.class)
class ReservationServiceImplTest {

    private static final LocalDate DEBUT = LocalDate.of(2026, 12, 10);
    private static final LocalDate FIN = LocalDate.of(2026, 12, 15);

    @Mock
    private IReservationRepository reservationRepository;
    @Mock
    private IClientRepository clientRepository;

    @InjectMocks
    private ReservationServiceImpl reservationService;

    private Reservation reservation;

    @BeforeEach
    void setUp() {
        reservation = new Reservation();
        reservation.setDateDebut(DEBUT);
        reservation.setDateFin(FIN);
        reservation.setStatut(StatutReservation.EN_ATTENTE);
    }

    @Test
    @DisplayName("create : une reservation avec des dates coherentes est enregistree")
    void create_datesCoherentes_estEnregistree() {
        when(reservationRepository.save(reservation)).thenReturn(reservation);

        assertThat(reservationService.create(reservation)).isSameAs(reservation);
    }

    @Test
    @DisplayName("create : refuse une date de fin avant la date de debut")
    void create_finAvantDebut_leveException() {
        reservation.setDateFin(DEBUT.minusDays(1));

        assertThatThrownBy(() -> reservationService.create(reservation))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("date de fin");
        verify(reservationRepository, never()).save(any());
    }

    @Test
    @DisplayName("create : accepte des dates non renseignees")
    void create_datesAbsentes_estEnregistree() {
        reservation.setDateDebut(null);
        reservation.setDateFin(null);
        when(reservationRepository.save(reservation)).thenReturn(reservation);

        assertThat(reservationService.create(reservation)).isSameAs(reservation);
    }

    @Test
    @DisplayName("create : refuse une reservation qui a deja un identifiant")
    void create_avecIdentifiant_leveException() {
        reservation.setIdReservation(3L);

        assertThatThrownBy(() -> reservationService.create(reservation))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("findById : 404 si la reservation n'existe pas")
    void findById_inexistante_leveResourceNotFound() {
        when(reservationRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> reservationService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("findAll : renvoie toutes les reservations")
    void findAll_renvoieLaListe() {
        when(reservationRepository.findAll()).thenReturn(List.of(reservation));

        assertThat(reservationService.findAll()).containsExactly(reservation);
    }

    @Test
    @DisplayName("update : met a jour les dates et le statut")
    void update_existante_metAJour() {
        Reservation existante = new Reservation();
        existante.setIdReservation(1L);
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(existante));
        when(reservationRepository.save(existante)).thenReturn(existante);

        Reservation resultat = reservationService.update(1L, reservation);

        assertThat(resultat.getDateDebut()).isEqualTo(DEBUT);
        assertThat(resultat.getDateFin()).isEqualTo(FIN);
        assertThat(resultat.getIdReservation()).isEqualTo(1L);
    }

    @Test
    @DisplayName("deleteById : supprime une reservation existante")
    void deleteById_existante_supprime() {
        when(reservationRepository.existsById(1L)).thenReturn(true);

        reservationService.deleteById(1L);

        verify(reservationRepository).deleteById(1L);
    }

    @Test
    @DisplayName("deleteById : 404 si la reservation n'existe pas")
    void deleteById_inexistante_leveResourceNotFound() {
        when(reservationRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> reservationService.deleteById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("Keywords : recherches par date")
    void keywords_rechercheParDate() {
        when(reservationRepository.findByDateDebutAfter(DEBUT)).thenReturn(List.of(reservation));
        when(reservationRepository.findByDateFinBefore(FIN)).thenReturn(List.of(reservation));

        assertThat(reservationService.findByDateDebutApres(DEBUT)).containsExactly(reservation);
        assertThat(reservationService.findByDateFinAvant(FIN)).containsExactly(reservation);
    }

    @Test
    @DisplayName("getReservationsByClient : renvoie les reservations d'un client existant")
    void getReservationsByClient_clientExistant() {
        when(clientRepository.existsById(1L)).thenReturn(true);
        when(reservationRepository.getReservationsByClient(1L)).thenReturn(List.of(reservation));

        assertThat(reservationService.getReservationsByClient(1L)).containsExactly(reservation);
    }

    @Test
    @DisplayName("getReservationsByClient : 404 si le client n'existe pas")
    void getReservationsByClient_clientInexistant_leveResourceNotFound() {
        when(clientRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> reservationService.getReservationsByClient(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Client");
    }

    @Test
    @DisplayName("count : compte en base (SELECT COUNT) sans charger les entites")
    void count_delegueAuRepository() {
        when(reservationRepository.count()).thenReturn(3L);

        assertThat(reservationService.count()).isEqualTo(3L);
    }
}
