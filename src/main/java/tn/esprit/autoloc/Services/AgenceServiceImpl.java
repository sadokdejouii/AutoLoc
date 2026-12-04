package tn.esprit.autoloc.Services;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.Entities.Agence;
import tn.esprit.autoloc.Exception.ResourceNotFoundException;
import tn.esprit.autoloc.Repositories.IAgenceRepository;

@Service
@RequiredArgsConstructor
public class AgenceServiceImpl implements IAgenceService {

    private final IAgenceRepository agenceRepository;

    @Override
    public Agence create(Agence entite) {
        if (entite.getIdAgence() != null) {
            throw new IllegalArgumentException("Nouveau Agence : identifiant deja renseigne");
        }
        verifier(entite);
        return agenceRepository.save(entite);
    }

    @Override
    public Agence findById(Long id) {
        return agenceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Agence", id));
    }

    @Override
    public List<Agence> findAll() {
        return agenceRepository.findAll();
    }

    @Override
    public Agence update(Long id, Agence entite) {
        Agence existant = findById(id);
        verifier(entite);
        existant.setNom(entite.getNom());
        existant.setVille(entite.getVille());
        existant.setAdresse(entite.getAdresse());
        existant.setTelephone(entite.getTelephone());
        // Les associations et l'identifiant ne sont pas modifies ici.
        return agenceRepository.save(existant);
    }

    @Override
    public void deleteById(Long id) {
        if (!agenceRepository.existsById(id)) {
            throw new ResourceNotFoundException("Agence", id);
        }
        agenceRepository.deleteById(id);
    }


    private void verifier(Agence entite) {
        if (entite.getNom() == null || entite.getNom().isBlank()) {
            throw new IllegalArgumentException("Agence : nom obligatoire");
        }
    }

    // =========================
    // KEYWORDS SPRING DATA JPA
    // =========================

    // Partie I - Scenario 4 : agences situees dans une ville donnee
    @Override
    public List<Agence> findByVille(String ville) {
        return agenceRepository.findByVille(ville);
    }

    // Partie II - Scenario 7 : agences dont le nom se termine par une chaine
    @Override
    public List<Agence> findByNomSeTerminantPar(String chaine) {
        return agenceRepository.findByNomEndingWith(chaine);
    }

    // =========================
    // JPQL
    // =========================

    // JPQL 3 : nombre de vehicules par agence -> [idAgence, nom, nombre]
    @Override
    public List<Object[]> countVehiculesByAgence() {
        return agenceRepository.countVehiculesByAgence();
    }
}
