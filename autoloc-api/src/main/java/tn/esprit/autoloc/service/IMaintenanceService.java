package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Maintenance;

import java.util.List;

public interface IMaintenanceService {

    Maintenance createMaintenance(Maintenance maintenance);

    Maintenance getMaintenanceById(Long idMaintenance);

    Maintenance updateMaintenance(Long idMaintenance, Maintenance maintenance);

    void deleteMaintenance(Long idMaintenance);

    List<Maintenance> getAllMaintenances();

    // Atelier 8 (complémentaire) : planifier une maintenance pour un véhicule
    Maintenance planifierMaintenance(Long idVehicule, Maintenance maintenance);
}
