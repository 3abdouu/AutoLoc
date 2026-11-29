package tn.esprit.autoloc.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IEquipementRepository;
import tn.esprit.autoloc.service.IEquipementService;
import tn.esprit.autoloc.web.dto.EquipementDetailsDTO;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EquipementServiceImpl implements IEquipementService {

    private final IEquipementRepository equipementRepository;

    @Override
    @Transactional
    public Equipement createEquipement(Equipement equipement) {
        Regles.sansIdentifiant(equipement.getIdEquipement());
        Regles.texteObligatoire(equipement.getLibelle(), "libelle");
        return equipementRepository.save(equipement);
    }

    @Override
    @Transactional(readOnly = true)
    public Equipement getEquipementById(Long idEquipement) {
        return equipementRepository.findById(idEquipement)
                .orElseThrow(() -> new ResourceNotFoundException("Équipement", idEquipement));
    }

    @Override
    @Transactional
    public Equipement updateEquipement(Long idEquipement, Equipement equipement) {
        Equipement existant = getEquipementById(idEquipement);
        Regles.texteObligatoire(equipement.getLibelle(), "libelle");
        existant.setLibelle(equipement.getLibelle());
        return equipementRepository.save(existant);
    }

    @Override
    @Transactional
    public void deleteEquipement(Long idEquipement) {
        equipementRepository.delete(getEquipementById(idEquipement));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Equipement> getAllEquipements() {
        return equipementRepository.findAll();
    }

    // ---------------------------------------------------------------- DTO statique

    @Override
    @Transactional(readOnly = true)
    public EquipementDetailsDTO getDetailsEquipement(Long idEquipement) {
        Equipement equipement = getEquipementById(idEquipement);

        // Conversion Entité -> DTO
        return convertToDto(equipement);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EquipementDetailsDTO> getDetailsEquipements() {
        return getAllEquipements().stream()
                .map(this::convertToDto)
                .toList();
    }

    private EquipementDetailsDTO convertToDto(Equipement equipement) {
        EquipementDetailsDTO dto = new EquipementDetailsDTO();
        dto.setLibelle(equipement.getLibelle());
        dto.setNombreVehicules(equipement.getVehicules().size());

        return dto;
    }
}
