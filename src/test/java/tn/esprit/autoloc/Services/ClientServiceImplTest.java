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

import tn.esprit.autoloc.Entities.Client;
import tn.esprit.autoloc.Exception.ResourceNotFoundException;
import tn.esprit.autoloc.Repositories.IClientRepository;

/** Tests unitaires de ClientServiceImpl : nom et email obligatoires, 404, JPQL. */
@ExtendWith(MockitoExtension.class)
class ClientServiceImplTest {

    @Mock
    private IClientRepository clientRepository;

    @InjectMocks
    private ClientServiceImpl clientService;

    private Client client;

    @BeforeEach
    void setUp() {
        client = new Client();
        client.setNom("Ben Salah");
        client.setPrenom("Amine");
        client.setEmail("amine@example.tn");
    }

    @Test
    void create_clientValide_estEnregistre() {
        when(clientRepository.save(client)).thenReturn(client);

        assertThat(clientService.create(client)).isSameAs(client);
    }

    @Test
    void create_sansNom_leveException() {
        client.setNom("");

        assertThatThrownBy(() -> clientService.create(client)).hasMessageContaining("nom obligatoire");
    }

    @Test
    void create_sansEmail_leveException() {
        client.setEmail(null);

        assertThatThrownBy(() -> clientService.create(client)).hasMessageContaining("email obligatoire");
    }

    @Test
    void create_avecIdentifiant_leveException() {
        client.setIdClient(1L);

        assertThatThrownBy(() -> clientService.create(client)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void findById_inexistant_leveResourceNotFound() {
        when(clientRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> clientService.findById(99L)).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void findAll_et_update() {
        Client existant = new Client();
        existant.setIdClient(1L);
        when(clientRepository.findAll()).thenReturn(List.of(client));
        when(clientRepository.findById(1L)).thenReturn(Optional.of(existant));
        when(clientRepository.save(existant)).thenReturn(existant);

        assertThat(clientService.findAll()).containsExactly(client);
        Client resultat = clientService.update(1L, client);
        assertThat(resultat.getEmail()).isEqualTo("amine@example.tn");
        assertThat(resultat.getIdClient()).isEqualTo(1L);
    }

    @Test
    void deleteById_existant_et_inexistant() {
        when(clientRepository.existsById(1L)).thenReturn(true);
        when(clientRepository.existsById(99L)).thenReturn(false);

        clientService.deleteById(1L);

        verify(clientRepository).deleteById(1L);
        assertThatThrownBy(() -> clientService.deleteById(99L)).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void countReservationsByClient_delegueAuRepository() {
        List<Object[]> stats = List.<Object[]>of(new Object[] {1L, "Ben Salah", "Amine", 2L});
        when(clientRepository.countReservationsByClient()).thenReturn(stats);

        assertThat(clientService.countReservationsByClient()).isSameAs(stats);
    }
}
