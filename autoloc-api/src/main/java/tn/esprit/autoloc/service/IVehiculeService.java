package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.web.dto.VehiculeDetailsDTO;

import java.util.List;

public interface IVehiculeService {

    Vehicule createVehicule(Vehicule vehicule);

    Vehicule getVehiculeById(Long idVehicule);

    Vehicule updateVehicule(Long idVehicule, Vehicule vehicule);

    void deleteVehicule(Long idVehicule);

    List<Vehicule> getAllVehicules();

    // ---- Atelier 8 : Vehicule * --- * Equipement, Agence 1 --- * Vehicule ----

    Vehicule affecterEquipement(Long idVehicule, Long idEquipement);

    Vehicule desaffecterEquipement(Long idVehicule, Long idEquipement);

    List<Equipement> getEquipements(Long idVehicule);

    Vehicule transfererVehicule(Long idVehicule, Long idAgenceCible);

    // DTO statique : conversion manuelle Entité -> DTO
    VehiculeDetailsDTO getDetailsVehicule(Long idVehicule);

    List<VehiculeDetailsDTO> getDetailsVehicules();
}
