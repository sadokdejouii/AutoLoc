package tn.esprit.autoloc.Services;

import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.Entities.Reservation;
import tn.esprit.autoloc.Exception.ResourceNotFoundException;
import tn.esprit.autoloc.Repositories.IClientRepository;
import tn.esprit.autoloc.Repositories.IReservationRepository;

@Service
@RequiredArgsConstructor
public class ReservationServiceImpl implements IReservationService {

    private final IReservationRepository reservationRepository;
    private final IClientRepository clientRepository;

    @Override
    public Reservation create(Reservation entite) {
        if (entite.getIdReservation() != null) {
            throw new IllegalArgumentException("Nouveau Reservation : identifiant deja renseigne");
        }
        verifier(entite);
        return reservationRepository.save(entite);
    }

    @Override
    public Reservation findById(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));
    }

    @Override
    public List<Reservation> findAll() {
        return reservationRepository.findAll();
    }

    @Override
    public long count() {
        return reservationRepository.count();
    }

    @Override
    public Reservation update(Long id, Reservation entite) {
        Reservation existant = findById(id);
        verifier(entite);
        existant.setDateDebut(entite.getDateDebut());
        existant.setDateFin(entite.getDateFin());
        existant.setStatut(entite.getStatut());
        // Les associations et l'identifiant ne sont pas modifies ici.
        return reservationRepository.save(existant);
    }

    @Override
    public void deleteById(Long id) {
        if (!reservationRepository.existsById(id)) {
            throw new ResourceNotFoundException("Reservation", id);
        }
        reservationRepository.deleteById(id);
    }


    private void verifier(Reservation entite) {
        if (entite.getDateDebut() != null && entite.getDateFin() != null && entite.getDateFin().isBefore(entite.getDateDebut())) {
            throw new IllegalArgumentException("Reservation : la date de fin precede la date de debut");
        }
    }

    // =========================
    // KEYWORDS SPRING DATA JPA
    // =========================

    // Partie V - Scenario 14 : reservations qui commencent apres une date donnee
    @Override
    public List<Reservation> findByDateDebutApres(LocalDate date) {
        return reservationRepository.findByDateDebutAfter(date);
    }

    // Partie V - Scenario 15 : reservations qui se terminent avant une date donnee
    @Override
    public List<Reservation> findByDateFinAvant(LocalDate date) {
        return reservationRepository.findByDateFinBefore(date);
    }

    // =========================
    // JPQL
    // =========================

    // JPQL 2 : reservations d'un client donne (404 si le client n'existe pas)
    @Override
    public List<Reservation> getReservationsByClient(Long idClient) {
        if (!clientRepository.existsById(idClient)) {
            throw new ResourceNotFoundException("Client", idClient);
        }
        return reservationRepository.getReservationsByClient(idClient);
    }
}
