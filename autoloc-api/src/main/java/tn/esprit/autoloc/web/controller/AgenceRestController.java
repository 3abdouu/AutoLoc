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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.service.IAgenceService;
import tn.esprit.autoloc.web.dto.AgenceDetailsDTO;

import java.util.List;

@Tag(name = "Agences", description = "Gestion des agences")
@RestController
@RequestMapping("/agences")
@RequiredArgsConstructor
public class AgenceRestController {

    private final IAgenceService agenceService;

    @Operation(summary = "Lister toutes les agences")
    @ApiResponse(responseCode = "200", description = "Liste des agences")
    @GetMapping
    public List<Agence> getAllAgences() {
        return agenceService.getAllAgences();
    }

    @Operation(summary = "Consulter une agence")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Agence trouvée"),
            @ApiResponse(responseCode = "404", description = "Agence introuvable")})
    @GetMapping("/{id}")
    public Agence getAgenceById(@Parameter(description = "Identifiant de l'agence") @PathVariable("id") Long idAgence) {
        return agenceService.getAgenceById(idAgence);
    }

    @Operation(summary = "Créer une agence")
    @ApiResponses({@ApiResponse(responseCode = "201", description = "Agence créée"),
            @ApiResponse(responseCode = "400", description = "Attribut obligatoire vide ou identifiant fourni")})
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Agence createAgence(@RequestBody Agence agence) {
        return agenceService.createAgence(agence);
    }

    @Operation(summary = "Modifier une agence")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Agence modifiée"),
            @ApiResponse(responseCode = "400", description = "Attribut obligatoire vide"),
            @ApiResponse(responseCode = "404", description = "Agence introuvable")})
    @PutMapping("/{id}")
    public Agence updateAgence(@Parameter(description = "Identifiant de l'agence") @PathVariable("id") Long idAgence,
            @RequestBody Agence agence) {
        return agenceService.updateAgence(idAgence, agence);
    }

    @Operation(summary = "Supprimer une agence")
    @ApiResponses({@ApiResponse(responseCode = "204", description = "Agence supprimée"),
            @ApiResponse(responseCode = "404", description = "Agence introuvable"),
            @ApiResponse(responseCode = "409", description = "Agence encore référencée (employés, véhicules)")})
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAgence(@Parameter(description = "Identifiant de l'agence") @PathVariable("id") Long idAgence) {
        agenceService.deleteAgence(idAgence);
    }

    @Operation(summary = "Rechercher des agences par ville")
    @ApiResponse(responseCode = "200", description = "Agences de la ville")
    @GetMapping("/recherche")
    public List<Agence> rechercherParVille(@Parameter(description = "Ville, ex. Tunis") @RequestParam String ville) {
        return agenceService.getAllAgences().stream()
                .filter(a -> a.getVille().equalsIgnoreCase(ville))
                .toList();
    }

    // ---------------------------------------------------------------- Atelier 8

    @Operation(summary = "Affecter un employé à une agence")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Employé affecté (renvoyé avec son agence)"),
            @ApiResponse(responseCode = "400", description = "Employé déjà affecté (à cette agence ou à une autre)"),
            @ApiResponse(responseCode = "404", description = "Agence ou employé introuvable")})
    @PostMapping("/{idAgence}/employes/{idEmploye}")
    public Employe affecterEmploye(@Parameter(description = "Identifiant de l'agence") @PathVariable Long idAgence,
            @Parameter(description = "Identifiant de l'employé") @PathVariable Long idEmploye) {
        return agenceService.affecterEmploye(idAgence, idEmploye);
    }

    @Operation(summary = "Désaffecter un employé de son agence", description = "L'employé n'est pas supprimé : il reste sans agence")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Employé désaffecté (agence = null)"),
            @ApiResponse(responseCode = "400", description = "L'employé n'est pas affecté à cette agence"),
            @ApiResponse(responseCode = "404", description = "Agence ou employé introuvable")})
    @DeleteMapping("/{idAgence}/employes/{idEmploye}")
    public Employe desaffecterEmploye(@Parameter(description = "Identifiant de l'agence") @PathVariable Long idAgence,
            @Parameter(description = "Identifiant de l'employé") @PathVariable Long idEmploye) {
        return agenceService.desaffecterEmploye(idAgence, idEmploye);
    }

    @Operation(summary = "Lister les employés d'une agence")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Employés de l'agence"),
            @ApiResponse(responseCode = "404", description = "Agence introuvable")})
    @GetMapping("/{idAgence}/employes")
    public List<Employe> getEmployes(@Parameter(description = "Identifiant de l'agence") @PathVariable Long idAgence) {
        return agenceService.getEmployes(idAgence);
    }

    @Operation(summary = "Ajouter un véhicule et l'affecter à l'agence", description = "Création et affectation en une seule opération")
    @ApiResponses({@ApiResponse(responseCode = "201", description = "Véhicule créé dans l'agence"),
            @ApiResponse(responseCode = "400", description = "Attribut manquant, tarif négatif ou identifiant fourni"),
            @ApiResponse(responseCode = "404", description = "Agence introuvable"),
            @ApiResponse(responseCode = "409", description = "Immatriculation déjà utilisée")})
    @PostMapping("/{idAgence}/vehicules")
    @ResponseStatus(HttpStatus.CREATED)
    public Vehicule ajouterVehicule(@Parameter(description = "Identifiant de l'agence") @PathVariable Long idAgence,
            @RequestBody Vehicule vehicule) {
        return agenceService.ajouterVehicule(idAgence, vehicule);
    }

    @Operation(summary = "Affecter un véhicule sans agence à une agence")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Véhicule affecté"),
            @ApiResponse(responseCode = "400", description = "Véhicule déjà affecté (à cette agence ou à une autre)"),
            @ApiResponse(responseCode = "404", description = "Agence ou véhicule introuvable")})
    @PostMapping("/{idAgence}/vehicules/{idVehicule}")
    public Vehicule affecterVehicule(@Parameter(description = "Identifiant de l'agence") @PathVariable Long idAgence,
            @Parameter(description = "Identifiant du véhicule") @PathVariable Long idVehicule) {
        return agenceService.affecterVehicule(idAgence, idVehicule);
    }

    @Operation(summary = "Désaffecter un véhicule de son agence", description = "Le véhicule n'est pas supprimé : il reste sans agence")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Véhicule désaffecté (agence = null)"),
            @ApiResponse(responseCode = "400", description = "Le véhicule n'est pas affecté à cette agence"),
            @ApiResponse(responseCode = "404", description = "Agence ou véhicule introuvable")})
    @DeleteMapping("/{idAgence}/vehicules/{idVehicule}")
    public Vehicule desaffecterVehicule(@Parameter(description = "Identifiant de l'agence") @PathVariable Long idAgence,
            @Parameter(description = "Identifiant du véhicule") @PathVariable Long idVehicule) {
        return agenceService.desaffecterVehicule(idAgence, idVehicule);
    }

    // ---------------------------------------------------------------- DTO statique

    @Operation(summary = "Lister les agences (DTO)", description = "Liste de AgenceDetailsDTO au lieu des entités Agence")
    @ApiResponse(responseCode = "200", description = "Liste des AgenceDetailsDTO")
    @GetMapping("/details")
    public List<AgenceDetailsDTO> getAllDetails() {
        return agenceService.getDetailsAgences();
    }

    @Operation(summary = "Détails d'une agence (DTO)", description = "Retourne un AgenceDetailsDTO au lieu de l'entité Agence")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Détails trouvés"),
            @ApiResponse(responseCode = "404", description = "Introuvable")})
    @GetMapping("/{id}/details")
    public AgenceDetailsDTO getDetails(@Parameter(description = "Identifiant") @PathVariable("id") Long idAgence) {
        return agenceService.getDetailsAgence(idAgence);
    }
}
