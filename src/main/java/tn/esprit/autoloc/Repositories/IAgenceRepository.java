package tn.esprit.autoloc.Repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.esprit.autoloc.Entities.Agence;

import org.springframework.data.jpa.repository.Query;

public interface IAgenceRepository extends JpaRepository<Agence, Long> {

    // =========================
    // KEYWORDS SPRING DATA JPA (methodes derivees, sans JPQL ni SQL)
    // =========================

    // Partie I - Scenario 4 : agences situees dans une ville donnee
    // SELECT a FROM Agence a WHERE a.ville = :ville
    List<Agence> findByVille(String ville);

    // Partie II - Scenario 7 : agences dont le nom se termine par une chaine
    // SELECT a FROM Agence a WHERE a.nom LIKE %:chaine
    List<Agence> findByNomEndingWith(String chaine);

    // =========================
    // JPQL
    // =========================

    // JPQL 3 : nombre de vehicules par agence -> [idAgence, nom, nombre]
    @Query("SELECT a.idAgence, a.nom, COUNT(v) FROM Agence a LEFT JOIN a.vehicules v GROUP BY a.idAgence, a.nom")
    List<Object[]> countVehiculesByAgence();
}
