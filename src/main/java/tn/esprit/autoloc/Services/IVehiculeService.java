package tn.esprit.autoloc.Services;

import tn.esprit.autoloc.Entities.CategorieVehicule;
import tn.esprit.autoloc.Entities.Vehicule;

import java.math.BigDecimal;
import java.util.List;

public interface IVehiculeService {
    Vehicule create(Vehicule vehicule);
    Vehicule findById(Long id);
    List<Vehicule> findAll();
    long count();   // SELECT COUNT(*) : evite findAll().size() (chapitre Qualite)
    Vehicule update(Long id, Vehicule vehicule);
    void deleteById(Long id);

    Vehicule affecterVehicule(Long idVehicule, Long idAgence);
    Vehicule affecterEquipement(Long idVehicule, Long idEquipement);
    Vehicule desaffecterEquipement(Long idVehicule, Long idEquipement);

    // Keywords Spring Data JPA
    List<Vehicule> findByMarque(String marque);                                     // 1
    List<Vehicule> findByCategorie(CategorieVehicule categorie);                    // 2
    List<Vehicule> findDisponibles();                                               // 3
    List<Vehicule> findByMarqueContenant(String chaine);                            // 5
    List<Vehicule> findByModeleCommencantPar(String chaine);                        // 6
    List<Vehicule> findByTarifSuperieurA(BigDecimal tarif);                         // 8
    List<Vehicule> findByTarifInferieurA(BigDecimal tarif);                         // 9
    List<Vehicule> findByTarifSuperieurOuEgalA(BigDecimal tarif);                   // 10
    List<Vehicule> findDisponiblesByMarque(String marque);                          // 11
    List<Vehicule> findByCategorieOu(CategorieVehicule categorie1, CategorieVehicule categorie2); // 12
    List<Vehicule> findByMarqueEtTarifInferieurA(String marque, BigDecimal tarif); // 13
    List<Vehicule> findDisponiblesTriesParTarif();                                  // 17
    List<Vehicule> findAllTriesParTarifDecroissant();                               // 18
    
    // JPQL
    List<Vehicule> getVehiculesByAgence(Long idAgence);
}