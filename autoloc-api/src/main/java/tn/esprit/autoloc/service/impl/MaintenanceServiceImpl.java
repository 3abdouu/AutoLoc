package tn.esprit.autoloc.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IMaintenanceRepository;
import tn.esprit.autoloc.service.IMaintenanceService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MaintenanceServiceImpl implements IMaintenanceService {

    private final IMaintenanceRepository maintenanceRepository;

    @Override
    public Maintenance createMaintenance(Maintenance maintenance) {
        Regles.sansIdentifiant(maintenance.getIdMaintenance());
        valider(maintenance);
        return maintenanceRepository.save(maintenance);
    }

    @Override
    public Maintenance getMaintenanceById(Long idMaintenance) {
        return maintenanceRepository.findById(idMaintenance)
                .orElseThrow(() -> new ResourceNotFoundException("Maintenance", idMaintenance));
    }

    @Override
    public Maintenance updateMaintenance(Long idMaintenance, Maintenance maintenance) {
        Maintenance existante = getMaintenanceById(idMaintenance);
        valider(maintenance);
        existante.setDateDebut(maintenance.getDateDebut());
        existante.setDateFin(maintenance.getDateFin());
        existante.setDescription(maintenance.getDescription());
        existante.setVehicule(maintenance.getVehicule());
        return maintenanceRepository.save(existante);
    }

    @Override
    public void deleteMaintenance(Long idMaintenance) {
        maintenanceRepository.delete(getMaintenanceById(idMaintenance));
    }

    @Override
    public List<Maintenance> getAllMaintenances() {
        return maintenanceRepository.findAll();
    }

    private void valider(Maintenance maintenance) {
        Regles.obligatoire(maintenance.getDateDebut(), "dateDebut");
        Regles.finApresDebut(maintenance.getDateDebut(), maintenance.getDateFin());
        Regles.obligatoire(maintenance.getVehicule(), "vehicule");
    }
}
