package tn.esprit.autoloc.Services;

import tn.esprit.autoloc.Entities.Client;
import java.util.List;

public interface IClientService {
    Client create(Client client);
    Client findById(Long id);
    List<Client> findAll();
    Client update(Long id, Client client);
    void deleteById(Long id);

    // JPQL
    List<Object[]> countReservationsByClient();
}
