package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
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
import org.springframework.web.bind.annotation.RequestHeader;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.service.IMaintenanceService;
import tn.esprit.autoloc.service.IVehiculeService;
import tn.esprit.autoloc.web.dto.VehiculeDTO;
import tn.esprit.autoloc.web.dto.VehiculeDetailsDTO;

import java.math.BigDecimal;
import java.util.List;

@Tag(name = "Véhicules", description = "Gestion du parc de véhicules")
@RestController
@RequestMapping("/vehicules")
@RequiredArgsConstructor
public class VehiculeRestController {

    private final IVehiculeService vehiculeService;
    private final IMaintenanceService maintenanceService;

    @Operation(summary = "Lister tous les véhicules")
    @ApiResponse(responseCode = "200", description = "Liste des véhicules")
    @GetMapping
    public List<Vehicule> getAllVehicules() {
        return vehiculeService.getAllVehicules();
    }

    @Operation(summary = "Consulter un véhicule")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Véhicule trouvé"),
            @ApiResponse(responseCode = "404", description = "Véhicule introuvable")})
    @GetMapping("/{id}")
    public Vehicule getVehiculeById(@Parameter(description = "Identifiant du véhicule") @PathVariable("id") Long idVehicule) {
        return vehiculeService.getVehiculeById(idVehicule);
    }

    @Operation(summary = "Créer un véhicule", description = "Agence imbriquée : { \"agence\": {\"idAgence\": 1} }")
    @ApiResponses({@ApiResponse(responseCode = "201", description = "Véhicule créé"),
            @ApiResponse(responseCode = "400", description = "Attribut manquant ou tarif journalier négatif"),
            @ApiResponse(responseCode = "409", description = "Immatriculation déjà utilisée")})
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Vehicule createVehicule(@Valid @RequestBody Vehicule vehicule) {
        return vehiculeService.createVehicule(vehicule);
    }

    @Operation(summary = "Modifier un véhicule")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Véhicule modifié"),
            @ApiResponse(responseCode = "400", description = "Attribut manquant ou tarif journalier négatif"),
            @ApiResponse(responseCode = "404", description = "Véhicule introuvable")})
    @PutMapping("/{id}")
    public Vehicule updateVehicule(@Parameter(description = "Identifiant du véhicule") @PathVariable("id") Long idVehicule,
            @Valid @RequestBody Vehicule vehicule) {
        return vehiculeService.updateVehicule(idVehicule, vehicule);
    }

    @Operation(summary = "Supprimer un véhicule")
    @ApiResponses({@ApiResponse(responseCode = "204", description = "Véhicule supprimé"),
            @ApiResponse(responseCode = "404", description = "Véhicule introuvable"),
            @ApiResponse(responseCode = "409", description = "Véhicule encore référencé (réservations, maintenances)")})
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteVehicule(@Parameter(description = "Identifiant du véhicule") @PathVariable("id") Long idVehicule) {
        vehiculeService.deleteVehicule(idVehicule);
    }

    @Operation(summary = "Rechercher des véhicules par marque et/ou statut")
    @ApiResponse(responseCode = "200", description = "Véhicules correspondants")
    @GetMapping("/recherche")
    public List<Vehicule> rechercherVehicules(@Parameter(description = "Marque, ex. Peugeot") @RequestParam(required = false) String marque,
            @Parameter(description = "Statut du véhicule") @RequestParam(required = false) StatutVehicule statut) {
        return vehiculeService.getAllVehicules().stream()
                .filter(v -> (marque == null || v.getMarque().equalsIgnoreCase(marque))
                        && (statut == null || v.getStatut() == statut))
                .toList();
    }

    @Operation(summary = "Lister les véhicules d'une catégorie")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Véhicules de la catégorie"),
            @ApiResponse(responseCode = "400", description = "Catégorie inconnue")})
    @GetMapping("/categorie/{categorie}")
    public List<Vehicule> getVehiculesByCategorie(@Parameter(description = "CITADINE, BERLINE, SUV ou UTILITAIRE") @PathVariable CategorieVehicule categorie) {
        return vehiculeService.getAllVehicules().stream()
                .filter(v -> v.getCategorie() == categorie)
                .toList();
    }

    @Operation(summary = "Changer le statut d'un véhicule")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Statut modifié"),
            @ApiResponse(responseCode = "404", description = "Véhicule introuvable")})
    @PatchMapping("/{id}/statut")
    public Vehicule changerStatut(@Parameter(description = "Identifiant du véhicule") @PathVariable("id") Long idVehicule,
            @Parameter(description = "Nouveau statut") @RequestParam StatutVehicule statut) {
        Vehicule vehicule = vehiculeService.getVehiculeById(idVehicule);
        vehicule.setStatut(statut);
        return vehiculeService.updateVehicule(idVehicule, vehicule);
    }

    @Operation(summary = "Modifier le tarif journalier d'un véhicule")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Tarif modifié"),
            @ApiResponse(responseCode = "400", description = "Tarif négatif"),
            @ApiResponse(responseCode = "404", description = "Véhicule introuvable")})
    @PatchMapping("/{id}/tarif")
    public Vehicule changerTarif(@Parameter(description = "Identifiant du véhicule") @PathVariable("id") Long idVehicule,
            @Parameter(description = "Nouveau tarif journalier") @RequestParam("valeur") BigDecimal tarifJournalier) {
        Vehicule vehicule = vehiculeService.getVehiculeById(idVehicule);
        vehicule.setTarifJournalier(tarifJournalier);
        return vehiculeService.updateVehicule(idVehicule, vehicule);
    }

    @Operation(summary = "Afficher le nombre de véhicules")
    @ApiResponse(responseCode = "200", description = "Nombre de véhicules et client HTTP appelant")
    @GetMapping("/info")
    public String info(@RequestHeader(value = "User-Agent", required = false) String userAgent) {
        return "Nombre de véhicules : " + vehiculeService.getAllVehicules().size() + " (client : " + userAgent + ")";
    }

    // ---------------------------------------------------------------- Atelier 8

    @Operation(summary = "Affecter un équipement à un véhicule")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Équipement affecté (ligne ajoutée dans vehicule_equipement)"),
            @ApiResponse(responseCode = "400", description = "Équipement déjà affecté à ce véhicule"),
            @ApiResponse(responseCode = "404", description = "Véhicule ou équipement introuvable")})
    @PostMapping("/{id}/equipements/{idEquipement}")
    public Vehicule affecterEquipement(@Parameter(description = "Identifiant du véhicule") @PathVariable("id") Long idVehicule,
            @Parameter(description = "Identifiant de l'équipement") @PathVariable Long idEquipement) {
        return vehiculeService.affecterEquipement(idVehicule, idEquipement);
    }

    @Operation(summary = "Retirer un équipement d'un véhicule", description = "Supprime le lien, pas l'équipement")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Équipement retiré (ligne supprimée de vehicule_equipement)"),
            @ApiResponse(responseCode = "400", description = "Équipement non affecté à ce véhicule"),
            @ApiResponse(responseCode = "404", description = "Véhicule ou équipement introuvable")})
    @DeleteMapping("/{id}/equipements/{idEquipement}")
    public Vehicule desaffecterEquipement(@Parameter(description = "Identifiant du véhicule") @PathVariable("id") Long idVehicule,
            @Parameter(description = "Identifiant de l'équipement") @PathVariable Long idEquipement) {
        return vehiculeService.desaffecterEquipement(idVehicule, idEquipement);
    }

    @Operation(summary = "Lister les équipements d'un véhicule")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Équipements du véhicule"),
            @ApiResponse(responseCode = "404", description = "Véhicule introuvable")})
    @GetMapping("/{id}/equipements")
    public List<Equipement> getEquipements(@Parameter(description = "Identifiant du véhicule") @PathVariable("id") Long idVehicule) {
        return vehiculeService.getEquipements(idVehicule);
    }

    @Operation(summary = "Transférer un véhicule vers une autre agence")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Véhicule transféré"),
            @ApiResponse(responseCode = "400", description = "Le véhicule appartient déjà à cette agence"),
            @ApiResponse(responseCode = "404", description = "Véhicule ou agence introuvable")})
    @PutMapping("/{id}/agence/{idAgence}")
    public Vehicule transfererVehicule(@Parameter(description = "Identifiant du véhicule") @PathVariable("id") Long idVehicule,
            @Parameter(description = "Identifiant de l'agence cible") @PathVariable Long idAgence) {
        return vehiculeService.transfererVehicule(idVehicule, idAgence);
    }

    @Operation(summary = "Planifier une maintenance pour un véhicule")
    @ApiResponses({@ApiResponse(responseCode = "201", description = "Maintenance planifiée"),
            @ApiResponse(responseCode = "400", description = "Date de début manquante ou date de fin antérieure"),
            @ApiResponse(responseCode = "404", description = "Véhicule introuvable")})
    @PostMapping("/{id}/maintenances")
    @ResponseStatus(HttpStatus.CREATED)
    public Maintenance planifierMaintenance(@Parameter(description = "Identifiant du véhicule") @PathVariable("id") Long idVehicule,
            @RequestBody Maintenance maintenance) {
        return maintenanceService.planifierMaintenance(idVehicule, maintenance);
    }

    // ---------------------------------------------------------------- DTO statique

    @Operation(summary = "Lister les véhicules (DTO)", description = "Liste de VehiculeDetailsDTO au lieu des entités Vehicule")
    @ApiResponse(responseCode = "200", description = "Liste des VehiculeDetailsDTO")
    @GetMapping("/details")
    public List<VehiculeDetailsDTO> getAllDetails() {
        return vehiculeService.getDetailsVehicules();
    }

    @Operation(summary = "Détails d'un véhicule (DTO)", description = "Retourne un VehiculeDetailsDTO au lieu de l'entité Vehicule")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Détails trouvés"),
            @ApiResponse(responseCode = "404", description = "Introuvable")})
    @GetMapping("/{id}/details")
    public VehiculeDetailsDTO getDetails(@Parameter(description = "Identifiant") @PathVariable("id") Long idVehicule) {
        return vehiculeService.getDetailsVehicule(idVehicule);
    }

    // ---------------------------------------------------------------- DTO avec MapStruct

    @Operation(summary = "Lister les véhicules (DTO MapStruct)", description = "Liste de VehiculeDTO générés par VehiculeMapper")
    @ApiResponse(responseCode = "200", description = "Liste des VehiculeDTO")
    @GetMapping("/dto")
    public List<VehiculeDTO> getAllDto() {
        return vehiculeService.getVehiculesDto();
    }

    @Operation(summary = "Consulter un véhicule (DTO MapStruct)", description = "Retourne un VehiculeDTO généré par VehiculeMapper")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Véhicule trouvé"),
            @ApiResponse(responseCode = "404", description = "Véhicule introuvable")})
    @GetMapping("/{id}/dto")
    public VehiculeDTO getDto(@Parameter(description = "Identifiant du véhicule") @PathVariable("id") Long idVehicule) {
        return vehiculeService.getVehiculeDto(idVehicule);
    }

    @Operation(summary = "Lister les véhicules d'une catégorie (DTO MapStruct)", description = "Liste de VehiculeDTO filtrée par catégorie")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "VehiculeDTO de la catégorie"),
            @ApiResponse(responseCode = "400", description = "Catégorie inconnue")})
    @GetMapping("/categorie/{categorie}/dto")
    public List<VehiculeDTO> getDtoByCategorie(@Parameter(description = "CITADINE, BERLINE, SUV ou UTILITAIRE") @PathVariable CategorieVehicule categorie) {
        return vehiculeService.getVehiculesDtoByCategorie(categorie);
    }

    @Operation(summary = "Véhicules d'une catégorie avec un tarif journalier entre min et max (DTO MapStruct)",
            description = "ex. /vehicules/categorie/CITADINE/tarif/50/100/dto (bornes incluses)")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "VehiculeDTO correspondants"),
            @ApiResponse(responseCode = "400", description = "Catégorie inconnue, montant négatif ou min > max")})
    @GetMapping("/categorie/{categorie}/tarif/{min}/{max}/dto")
    public List<VehiculeDTO> getDtoByCategorieAndTarifBetween(
            @Parameter(description = "CITADINE, BERLINE, SUV ou UTILITAIRE") @PathVariable CategorieVehicule categorie,
            @Parameter(description = "Tarif journalier minimum") @PathVariable BigDecimal min,
            @Parameter(description = "Tarif journalier maximum") @PathVariable BigDecimal max) {
        return vehiculeService.getVehiculesDtoByCategorieAndTarifBetween(categorie, min, max);
    }

    @Operation(summary = "Véhicules d'une catégorie appartenant à une agence (DTO MapStruct)",
            description = "Nom de l'agence sans tenir compte des majuscules, ex. /vehicules/categorie/CITADINE/agence/autoloc tunis centre/dto")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "VehiculeDTO correspondants"),
            @ApiResponse(responseCode = "400", description = "Catégorie inconnue")})
    @GetMapping("/categorie/{categorie}/agence/{nomAgence}/dto")
    public List<VehiculeDTO> getDtoByCategorieAndNomAgence(
            @Parameter(description = "CITADINE, BERLINE, SUV ou UTILITAIRE") @PathVariable CategorieVehicule categorie,
            @Parameter(description = "Nom de l'agence (majuscules ignorées)") @PathVariable String nomAgence) {
        return vehiculeService.getVehiculesDtoByCategorieAndNomAgence(categorie, nomAgence);
    }
}
