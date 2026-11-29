package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.format.annotation.DateTimeFormat;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.service.IMaintenanceService;
import tn.esprit.autoloc.web.dto.MaintenanceDetailsDTO;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "Maintenances", description = "Gestion des maintenances des véhicules")
@RestController
@RequestMapping("/maintenances")
@RequiredArgsConstructor
public class MaintenanceRestController {

    private final IMaintenanceService maintenanceService;

    @Operation(summary = "Lister toutes les maintenances")
    @ApiResponse(responseCode = "200", description = "Liste des maintenances")
    @GetMapping
    public List<Maintenance> getAllMaintenances() {
        return maintenanceService.getAllMaintenances();
    }

    @Operation(summary = "Consulter une maintenance")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Maintenance trouvée"),
            @ApiResponse(responseCode = "404", description = "Maintenance introuvable")})
    @GetMapping("/{id}")
    public Maintenance getMaintenanceById(@Parameter(description = "Identifiant de la maintenance") @PathVariable("id") Long idMaintenance) {
        return maintenanceService.getMaintenanceById(idMaintenance);
    }

    @Operation(summary = "Créer une maintenance", description = "Véhicule imbriqué : { \"vehicule\": {\"idVehicule\": 1} }")
    @ApiResponses({@ApiResponse(responseCode = "201", description = "Maintenance créée"),
            @ApiResponse(responseCode = "400", description = "Date de fin antérieure à la date de début ou véhicule manquant")})
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Maintenance createMaintenance(@RequestBody Maintenance maintenance) {
        return maintenanceService.createMaintenance(maintenance);
    }

    @Operation(summary = "Modifier une maintenance")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Maintenance modifiée"),
            @ApiResponse(responseCode = "400", description = "Date de fin antérieure à la date de début"),
            @ApiResponse(responseCode = "404", description = "Maintenance introuvable")})
    @PutMapping("/{id}")
    public Maintenance updateMaintenance(@Parameter(description = "Identifiant de la maintenance") @PathVariable("id") Long idMaintenance,
            @RequestBody Maintenance maintenance) {
        return maintenanceService.updateMaintenance(idMaintenance, maintenance);
    }

    @Operation(summary = "Supprimer une maintenance")
    @ApiResponses({@ApiResponse(responseCode = "204", description = "Maintenance supprimée"),
            @ApiResponse(responseCode = "404", description = "Maintenance introuvable")})
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMaintenance(@Parameter(description = "Identifiant de la maintenance") @PathVariable("id") Long idMaintenance) {
        maintenanceService.deleteMaintenance(idMaintenance);
    }

    @Operation(summary = "Lister les maintenances en cours (sans date de fin)")
    @ApiResponse(responseCode = "200", description = "Maintenances en cours")
    @GetMapping("/en-cours")
    public List<Maintenance> getMaintenancesEnCours() {
        return maintenanceService.getAllMaintenances().stream()
                .filter(m -> m.getDateFin() == null)
                .toList();
    }

    @Operation(summary = "Clôturer une maintenance")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Maintenance clôturée"),
            @ApiResponse(responseCode = "400", description = "Date de fin antérieure à la date de début"),
            @ApiResponse(responseCode = "404", description = "Maintenance introuvable")})
    @PatchMapping("/{id}/cloturer")
    public Maintenance cloturerMaintenance(@Parameter(description = "Identifiant de la maintenance") @PathVariable("id") Long idMaintenance,
            @Parameter(description = "Date de fin (aujourd'hui par défaut)")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        Maintenance maintenance = maintenanceService.getMaintenanceById(idMaintenance);
        maintenance.setDateFin(dateFin != null ? dateFin : LocalDate.now());
        return maintenanceService.updateMaintenance(idMaintenance, maintenance);
    }

    // ---------------------------------------------------------------- DTO statique

    @Operation(summary = "Lister les maintenances (DTO)", description = "Liste de MaintenanceDetailsDTO au lieu des entités Maintenance")
    @ApiResponse(responseCode = "200", description = "Liste des MaintenanceDetailsDTO")
    @GetMapping("/details")
    public List<MaintenanceDetailsDTO> getAllDetails() {
        return maintenanceService.getDetailsMaintenances();
    }

    @Operation(summary = "Détails d'une maintenance (DTO)", description = "Retourne un MaintenanceDetailsDTO au lieu de l'entité Maintenance")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Détails trouvés"),
            @ApiResponse(responseCode = "404", description = "Introuvable")})
    @GetMapping("/{id}/details")
    public MaintenanceDetailsDTO getDetails(@Parameter(description = "Identifiant") @PathVariable("id") Long idMaintenance) {
        return maintenanceService.getDetailsMaintenance(idMaintenance);
    }
}
