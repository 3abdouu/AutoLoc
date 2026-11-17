package tn.esprit.autoloc.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.service.IVehiculeService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VehiculeServiceImpl implements IVehiculeService {

    private final IVehiculeRepository vehiculeRepository;

    @Override
    public Vehicule createVehicule(Vehicule vehicule) {
        Regles.sansIdentifiant(vehicule.getIdVehicule());
        valider(vehicule);
        return vehiculeRepository.save(vehicule);
    }

    @Override
    public Vehicule getVehiculeById(Long idVehicule) {
        return vehiculeRepository.findById(idVehicule)
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule", idVehicule));
    }

    @Override
    public Vehicule updateVehicule(Long idVehicule, Vehicule vehicule) {
        Vehicule existant = getVehiculeById(idVehicule);
        valider(vehicule);
        existant.setImmatriculation(vehicule.getImmatriculation());
        existant.setMarque(vehicule.getMarque());
        existant.setModele(vehicule.getModele());
        existant.setCategorie(vehicule.getCategorie());
        existant.setTarifJournalier(vehicule.getTarifJournalier());
        existant.setStatut(vehicule.getStatut());
        existant.setAgence(vehicule.getAgence());
        if (vehicule.getEquipements() != null && existant.getEquipements() != vehicule.getEquipements()) {
            existant.setEquipements(vehicule.getEquipements());
        }
        return vehiculeRepository.save(existant);
    }

    @Override
    public void deleteVehicule(Long idVehicule) {
        vehiculeRepository.delete(getVehiculeById(idVehicule));
    }

    @Override
    public List<Vehicule> getAllVehicules() {
        return vehiculeRepository.findAll();
    }

    private void valider(Vehicule vehicule) {
        Regles.texteObligatoire(vehicule.getImmatriculation(), "immatriculation");
        Regles.texteObligatoire(vehicule.getMarque(), "marque");
        Regles.texteObligatoire(vehicule.getModele(), "modele");
        Regles.obligatoire(vehicule.getCategorie(), "categorie");
        Regles.obligatoire(vehicule.getStatut(), "statut");
        Regles.positifOuNul(vehicule.getTarifJournalier(), "tarifJournalier");
        Regles.obligatoire(vehicule.getAgence(), "agence");
    }
}
