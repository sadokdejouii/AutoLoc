package tn.esprit.autoloc.Repositories;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.esprit.autoloc.Entities.CategorieVehicule;
import tn.esprit.autoloc.Entities.StatutVehicule;
import tn.esprit.autoloc.Entities.Vehicule;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface IVehiculeRepository
        extends JpaRepository<Vehicule, Long> {

    // =========================
    // KEYWORDS SPRING DATA JPA (methodes derivees, sans JPQL ni SQL)
    // =========================

    // ----- Partie I : recherches simples -----

    // Scenario 1 : vehicules ayant une marque precise
    // SELECT v FROM Vehicule v WHERE v.marque = :marque
    List<Vehicule> findByMarque(String marque);

    // Scenario 2 : vehicules d'une categorie donnee
    // SELECT v FROM Vehicule v WHERE v.categorie = :categorie
    List<Vehicule> findByCategorie(CategorieVehicule categorie);

    // Scenario 3 : vehicules ayant un statut donne (le service passe DISPONIBLE)
    // SELECT v FROM Vehicule v WHERE v.statut = :statut
    List<Vehicule> findByStatut(StatutVehicule statut);

    // ----- Partie II : recherches partielles -----

    // Scenario 5 : vehicules dont la marque contient une chaine
    // SELECT v FROM Vehicule v WHERE v.marque LIKE %:chaine%
    List<Vehicule> findByMarqueContaining(String chaine);

    // Scenario 6 : vehicules dont le modele commence par une chaine
    // SELECT v FROM Vehicule v WHERE v.model LIKE :chaine%
    List<Vehicule> findByModelStartingWith(String chaine);

    // ----- Partie III : comparaisons numeriques -----

    // Scenario 8 : vehicules dont le tarif est superieur a une valeur (ex. 100 DT)
    // SELECT v FROM Vehicule v WHERE v.tarifJournalier > :tarif
    List<Vehicule> findByTarifJournalierGreaterThan(BigDecimal tarif);

    // Scenario 9 : vehicules dont le tarif est inferieur a une valeur (ex. 50 DT)
    // SELECT v FROM Vehicule v WHERE v.tarifJournalier < :tarif
    List<Vehicule> findByTarifJournalierLessThan(BigDecimal tarif);

    // Scenario 10 : vehicules dont le tarif est superieur ou egal a une valeur (ex. 80 DT)
    // SELECT v FROM Vehicule v WHERE v.tarifJournalier >= :tarif
    List<Vehicule> findByTarifJournalierGreaterThanEqual(BigDecimal tarif);

    // ----- Partie IV : combinaison de plusieurs criteres -----

    // Scenario 11 : vehicules d'une marque donnee ET ayant un statut donne (DISPONIBLE)
    // SELECT v FROM Vehicule v WHERE v.marque = :marque AND v.statut = :statut
    List<Vehicule> findByMarqueAndStatut(String marque, StatutVehicule statut);

    // Scenario 12 : vehicules d'une categorie OU d'une autre (SUV OU BERLINE)
    // SELECT v FROM Vehicule v WHERE v.categorie = :categorie1 OR v.categorie = :categorie2
    List<Vehicule> findByCategorieOrCategorie(CategorieVehicule categorie1, CategorieVehicule categorie2);

    // Scenario 13 : vehicules d'une marque donnee ET dont le tarif est inferieur a une valeur (100 DT)
    // SELECT v FROM Vehicule v WHERE v.marque = :marque AND v.tarifJournalier < :tarif
    List<Vehicule> findByMarqueAndTarifJournalierLessThan(String marque, BigDecimal tarif);

    // ----- Partie VI : tri des resultats -----

    // Scenario 17 : vehicules d'un statut donne (DISPONIBLE) tries par tarif croissant
    // SELECT v FROM Vehicule v WHERE v.statut = :statut ORDER BY v.tarifJournalier ASC
    List<Vehicule> findByStatutOrderByTarifJournalierAsc(StatutVehicule statut);

    // Scenario 18 : tous les vehicules tries par tarif decroissant
    // SELECT v FROM Vehicule v ORDER BY v.tarifJournalier DESC
    List<Vehicule> findAllByOrderByTarifJournalierDesc();

    // =========================
    // JPQL
    // =========================

    // JPQL 1 : vehicules d'une agence donnee
    @Query("SELECT v FROM Vehicule v WHERE v.agence.idAgence = :idAgence")
    List<Vehicule> getVehiculesByAgence(@Param("idAgence") Long idAgence);
}
