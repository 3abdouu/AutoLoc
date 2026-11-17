package tn.esprit.autoloc.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IMaintenanceRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.service.IMaintenanceService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MaintenanceServiceImpl implements IMaintenanceService {

    private final IMaintenanceRepository maintenanceRepository;
    private final IVehiculeRepository vehiculeRepository;

    @Override
    @Transactional
    public Maintenance createMaintenance(Maintenance maintenance) {
        Regles.sansIdentifiant(maintenance.getIdMaintenance());
        valider(maintenance);
        Regles.obligatoire(maintenance.getVehicule(), "vehicule");
        return maintenanceRepository.save(maintenance);
    }

    @Override
    @Transactional(readOnly = true)
    public Maintenance getMaintenanceById(Long idMaintenance) {
        return maintenanceRepository.findById(idMaintenance)
                .orElseThrow(() -> new ResourceNotFoundException("Maintenance", idMaintenance));
    }

    @Override
    @Transactional
    public Maintenance updateMaintenance(Long idMaintenance, Maintenance maintenance) {
        Maintenance existante = getMaintenanceById(idMaintenance);
        valider(maintenance);
        // attributs simples : le véhicule d'une maintenance ne change pas
        existante.setDateDebut(maintenance.getDateDebut());
        existante.setDateFin(maintenance.getDateFin());
        existante.setDescription(maintenance.getDescription());
        return maintenanceRepository.save(existante);
    }

    @Override
    @Transactional
    public void deleteMaintenance(Long idMaintenance) {
        maintenanceRepository.delete(getMaintenanceById(idMaintenance));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Maintenance> getAllMaintenances() {
        return maintenanceRepository.findAll();
    }

    @Override
    @Transactional
    public Maintenance planifierMaintenance(Long idVehicule, Maintenance maintenance) {
        Regles.sansIdentifiant(maintenance.getIdMaintenance());
        valider(maintenance);
        Vehicule vehicule = vehiculeRepository.findById(idVehicule)
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule", idVehicule));
        // Maintenance -> Vehicule est unidirectionnelle : seul le côté propriétaire est renseigné
        maintenance.setVehicule(vehicule);
        return maintenanceRepository.save(maintenance);
    }

    private void valider(Maintenance maintenance) {
        Regles.obligatoire(maintenance.getDateDebut(), "dateDebut");
        Regles.finApresDebut(maintenance.getDateDebut(), maintenance.getDateFin());
    }
}
