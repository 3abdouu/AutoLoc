package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.web.dto.EquipementDetailsDTO;

import java.util.List;

public interface IEquipementService {

    Equipement createEquipement(Equipement equipement);

    Equipement getEquipementById(Long idEquipement);

    Equipement updateEquipement(Long idEquipement, Equipement equipement);

    void deleteEquipement(Long idEquipement);

    List<Equipement> getAllEquipements();

    // DTO statique : conversion manuelle Entité -> DTO
    EquipementDetailsDTO getDetailsEquipement(Long idEquipement);

    List<EquipementDetailsDTO> getDetailsEquipements();
}
