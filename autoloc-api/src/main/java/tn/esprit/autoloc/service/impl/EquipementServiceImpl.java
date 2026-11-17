package tn.esprit.autoloc.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IEquipementRepository;
import tn.esprit.autoloc.service.IEquipementService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EquipementServiceImpl implements IEquipementService {

    private final IEquipementRepository equipementRepository;

    @Override
    public Equipement createEquipement(Equipement equipement) {
        Regles.sansIdentifiant(equipement.getIdEquipement());
        Regles.texteObligatoire(equipement.getLibelle(), "libelle");
        return equipementRepository.save(equipement);
    }

    @Override
    public Equipement getEquipementById(Long idEquipement) {
        return equipementRepository.findById(idEquipement)
                .orElseThrow(() -> new ResourceNotFoundException("Équipement", idEquipement));
    }

    @Override
    public Equipement updateEquipement(Long idEquipement, Equipement equipement) {
        Equipement existant = getEquipementById(idEquipement);
        Regles.texteObligatoire(equipement.getLibelle(), "libelle");
        existant.setLibelle(equipement.getLibelle());
        return equipementRepository.save(existant);
    }

    @Override
    public void deleteEquipement(Long idEquipement) {
        equipementRepository.delete(getEquipementById(idEquipement));
    }

    @Override
    public List<Equipement> getAllEquipements() {
        return equipementRepository.findAll();
    }
}
