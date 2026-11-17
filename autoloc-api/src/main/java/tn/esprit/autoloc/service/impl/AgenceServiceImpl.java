package tn.esprit.autoloc.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.service.IAgenceService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AgenceServiceImpl implements IAgenceService {

    private final IAgenceRepository agenceRepository;

    @Override
    public Agence createAgence(Agence agence) {
        Regles.sansIdentifiant(agence.getIdAgence());
        valider(agence);
        return agenceRepository.save(agence);
    }

    @Override
    public Agence getAgenceById(Long idAgence) {
        return agenceRepository.findById(idAgence)
                .orElseThrow(() -> new ResourceNotFoundException("Agence", idAgence));
    }

    @Override
    public Agence updateAgence(Long idAgence, Agence agence) {
        Agence existante = getAgenceById(idAgence);
        valider(agence);
        // on recopie uniquement les attributs modifiables (les listes employes/vehicules ne bougent pas)
        existante.setNom(agence.getNom());
        existante.setVille(agence.getVille());
        existante.setAdresse(agence.getAdresse());
        existante.setTelephone(agence.getTelephone());
        return agenceRepository.save(existante);
    }

    @Override
    public void deleteAgence(Long idAgence) {
        agenceRepository.delete(getAgenceById(idAgence));
    }

    @Override
    public List<Agence> getAllAgences() {
        return agenceRepository.findAll();
    }

    private void valider(Agence agence) {
        Regles.texteObligatoire(agence.getNom(), "nom");
        Regles.texteObligatoire(agence.getVille(), "ville");
        Regles.texteObligatoire(agence.getAdresse(), "adresse");
    }
}
