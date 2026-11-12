package tn.esprit.autoloc.Services;

import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.autoloc.Entities.Agence;
import tn.esprit.autoloc.Entities.Equipement;
import tn.esprit.autoloc.Entities.Vehicule;

import tn.esprit.autoloc.Exception.ResourceNotFoundException;

import tn.esprit.autoloc.Repositories.IAgenceRepository;
import tn.esprit.autoloc.Repositories.IEquipementRepository;
import tn.esprit.autoloc.Repositories.IVehiculeRepository;

@Service
@RequiredArgsConstructor
public class VehiculeServiceImpl implements IVehiculeService {

    private static final String VEHICULE_INTROUVABLE = "Véhicule introuvable";
    private static final String EQUIPEMENT_INTROUVABLE = "Equipement introuvable";

    private final IVehiculeRepository vehiculeRepository;
    private final IAgenceRepository agenceRepository;
    private final IEquipementRepository equipementRepository;

    // =========================
    // CRUD
    // =========================

    @Override
    public Vehicule create(Vehicule entite) {
        if (entite.getIdVehicule() != null) {
            throw new IllegalArgumentException(
                    "Nouveau Vehicule : identifiant deja renseigne"
            );
        }

        verifier(entite);
        return vehiculeRepository.save(entite);
    }

    @Override
    public Vehicule findById(Long id) {
        return vehiculeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule", id));
    }

    @Override
    public List<Vehicule> findAll() {
        return vehiculeRepository.findAll();
    }

    @Override
    public Vehicule update(Long id, Vehicule entite) {
        Vehicule existant = findById(id);

        verifier(entite);

        existant.setImmatriculation(entite.getImmatriculation());
        existant.setMarque(entite.getMarque());
        existant.setModel(entite.getModel());
        existant.setCategorie(entite.getCategorie());
        existant.setTarifJournalier(entite.getTarifJournalier());
        existant.setStatut(entite.getStatut());

        return vehiculeRepository.save(existant);
    }

    @Override
    public void deleteById(Long id) {
        if (!vehiculeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Vehicule", id);
        }

        vehiculeRepository.deleteById(id);
    }

    private void verifier(Vehicule entite) {
        if (entite.getTarifJournalier() == null
                || entite.getTarifJournalier().signum() < 0) {
            throw new IllegalArgumentException(
                    "Vehicule : tarifJournalier ne peut pas etre negatif"
            );
        }
    }

    // =========================
    // AFFECTATION VEHICULE -> AGENCE
    // ManyToOne
    // =========================

    @Override
    @Transactional
    public Vehicule affecterVehicule(Long idVehicule, Long idAgence) {

        Vehicule vehicule = vehiculeRepository.findById(idVehicule)
                .orElseThrow(() -> new RuntimeException(VEHICULE_INTROUVABLE));

        Agence agence = agenceRepository.findById(idAgence)
                .orElseThrow(() -> new RuntimeException("Agence introuvable"));

        vehicule.setAgence(agence);

        return vehiculeRepository.save(vehicule);
    }

    // =========================
    // AFFECTATION EQUIPEMENT -> VEHICULE
    // ManyToMany
    // =========================

    @Override
    @Transactional
    public Vehicule affecterEquipement(Long idVehicule, Long idEquipement) {

        Vehicule vehicule = vehiculeRepository.findById(idVehicule)
                .orElseThrow(() -> new RuntimeException(VEHICULE_INTROUVABLE));

        Equipement equipement = equipementRepository.findById(idEquipement)
                .orElseThrow(() -> new RuntimeException(EQUIPEMENT_INTROUVABLE));

        if (vehicule.getEquipements() == null) {
            vehicule.setEquipements(new java.util.ArrayList<>());
        }

        boolean dejaAffecte = vehicule.getEquipements().stream()
                .anyMatch(e -> e.getIdEquipement().equals(idEquipement));

        if (!dejaAffecte) {
            vehicule.getEquipements().add(equipement);
        }

        return vehiculeRepository.save(vehicule);
    }

    // =========================
    // DESAFFECTATION EQUIPEMENT -> VEHICULE
    // ManyToMany
    // =========================

    @Override
    @Transactional
    public Vehicule desaffecterEquipement(Long idVehicule, Long idEquipement) {

        Vehicule vehicule = vehiculeRepository.findById(idVehicule)
                .orElseThrow(() -> new RuntimeException(VEHICULE_INTROUVABLE));

        Equipement equipement = equipementRepository.findById(idEquipement)
                .orElseThrow(() -> new RuntimeException(EQUIPEMENT_INTROUVABLE));

        if (vehicule.getEquipements() != null) {
            vehicule.getEquipements().removeIf(
                    e -> e.getIdEquipement().equals(equipement.getIdEquipement())
            );
        }

        return vehiculeRepository.save(vehicule);
    }
}
