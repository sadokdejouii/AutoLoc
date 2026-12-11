package tn.esprit.autoloc.Services;

import java.math.BigDecimal;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.autoloc.Entities.Agence;
import tn.esprit.autoloc.Entities.CategorieVehicule;
import tn.esprit.autoloc.Entities.Equipement;
import tn.esprit.autoloc.Entities.StatutVehicule;
import tn.esprit.autoloc.Entities.Vehicule;

import tn.esprit.autoloc.Exception.ResourceNotFoundException;

import tn.esprit.autoloc.Repositories.IAgenceRepository;
import tn.esprit.autoloc.Repositories.IEquipementRepository;
import tn.esprit.autoloc.Repositories.IVehiculeRepository;

@Service
@RequiredArgsConstructor
public class VehiculeServiceImpl implements IVehiculeService {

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
    public long count() {
        return vehiculeRepository.count();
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

        Vehicule vehicule = findById(idVehicule);
        Agence agence = findAgence(idAgence);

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

        Vehicule vehicule = findById(idVehicule);
        Equipement equipement = findEquipement(idEquipement);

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

        Vehicule vehicule = findById(idVehicule);
        findEquipement(idEquipement); // 404 si l'equipement n'existe pas

        vehicule.getEquipements().removeIf(
                e -> e.getIdEquipement().equals(idEquipement)
        );

        return vehiculeRepository.save(vehicule);
    }

    // =========================
    // KEYWORDS SPRING DATA JPA
    // =========================

    // Partie I - Scenario 1 : vehicules d'une marque precise
    @Override
    public List<Vehicule> findByMarque(String marque) {
        return vehiculeRepository.findByMarque(marque);
    }

    // Partie I - Scenario 2 : vehicules d'une categorie donnee
    @Override
    public List<Vehicule> findByCategorie(CategorieVehicule categorie) {
        return vehiculeRepository.findByCategorie(categorie);
    }

    // Partie I - Scenario 3 : vehicules DISPONIBLES (regle metier : le statut est fixe ici)
    @Override
    public List<Vehicule> findDisponibles() {
        return vehiculeRepository.findByStatut(StatutVehicule.DISPONIBLE);
    }

    // Partie II - Scenario 5 : vehicules dont la marque contient une chaine
    @Override
    public List<Vehicule> findByMarqueContenant(String chaine) {
        return vehiculeRepository.findByMarqueContaining(chaine);
    }

    // Partie II - Scenario 6 : vehicules dont le modele commence par une chaine
    @Override
    public List<Vehicule> findByModeleCommencantPar(String chaine) {
        return vehiculeRepository.findByModelStartingWith(chaine);
    }

    // Partie III - Scenario 8 : vehicules dont le tarif est superieur a une valeur
    @Override
    public List<Vehicule> findByTarifSuperieurA(BigDecimal tarif) {
        return vehiculeRepository.findByTarifJournalierGreaterThan(tarif);
    }

    // Partie III - Scenario 9 : vehicules dont le tarif est inferieur a une valeur
    @Override
    public List<Vehicule> findByTarifInferieurA(BigDecimal tarif) {
        return vehiculeRepository.findByTarifJournalierLessThan(tarif);
    }

    // Partie III - Scenario 10 : vehicules dont le tarif est superieur ou egal a une valeur
    @Override
    public List<Vehicule> findByTarifSuperieurOuEgalA(BigDecimal tarif) {
        return vehiculeRepository.findByTarifJournalierGreaterThanEqual(tarif);
    }

    // Partie IV - Scenario 11 : vehicules DISPONIBLES d'une marque donnee
    @Override
    public List<Vehicule> findDisponiblesByMarque(String marque) {
        return vehiculeRepository.findByMarqueAndStatut(marque, StatutVehicule.DISPONIBLE);
    }

    // Partie IV - Scenario 12 : vehicules d'une categorie OU d'une autre (SUV OU BERLINE)
    @Override
    public List<Vehicule> findByCategorieOu(CategorieVehicule categorie1, CategorieVehicule categorie2) {
        return vehiculeRepository.findByCategorieOrCategorie(categorie1, categorie2);
    }

    // Partie IV - Scenario 13 : vehicules d'une marque ET dont le tarif est inferieur a une valeur
    @Override
    public List<Vehicule> findByMarqueEtTarifInferieurA(String marque, BigDecimal tarif) {
        return vehiculeRepository.findByMarqueAndTarifJournalierLessThan(marque, tarif);
    }

    // Partie VI - Scenario 17 : vehicules DISPONIBLES tries par tarif croissant
    @Override
    public List<Vehicule> findDisponiblesTriesParTarif() {
        return vehiculeRepository.findByStatutOrderByTarifJournalierAsc(StatutVehicule.DISPONIBLE);
    }

    // Partie VI - Scenario 18 : tous les vehicules tries par tarif decroissant
    @Override
    public List<Vehicule> findAllTriesParTarifDecroissant() {
        return vehiculeRepository.findAllByOrderByTarifJournalierDesc();
    }

    // =========================
    // JPQL
    // =========================

    // JPQL 1 : vehicules d'une agence donnee (404 si l'agence n'existe pas)
    @Override
    public List<Vehicule> getVehiculesByAgence(Long idAgence) {
        if (!agenceRepository.existsById(idAgence)) {
            throw new ResourceNotFoundException("Agence", idAgence);
        }
        return vehiculeRepository.getVehiculesByAgence(idAgence);
    }

    // =========================
    // METHODES UTILITAIRES
    // =========================

    private Agence findAgence(Long idAgence) {
        return agenceRepository.findById(idAgence)
                .orElseThrow(() -> new ResourceNotFoundException("Agence", idAgence));
    }

    private Equipement findEquipement(Long idEquipement) {
        return equipementRepository.findById(idEquipement)
                .orElseThrow(() -> new ResourceNotFoundException("Equipement", idEquipement));
    }
}
