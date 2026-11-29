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
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.service.IEquipementService;
import tn.esprit.autoloc.web.dto.EquipementDetailsDTO;

import java.util.List;

@Tag(name = "Équipements", description = "Gestion des équipements (GPS, siège bébé...)")
@RestController
@RequestMapping("/equipements")
@RequiredArgsConstructor
public class EquipementRestController {

    private final IEquipementService equipementService;

    @Operation(summary = "Lister tous les équipements")
    @ApiResponse(responseCode = "200", description = "Liste des équipements")
    @GetMapping
    public List<Equipement> getAllEquipements() {
        return equipementService.getAllEquipements();
    }

    @Operation(summary = "Consulter un équipement")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Équipement trouvé"),
            @ApiResponse(responseCode = "404", description = "Équipement introuvable")})
    @GetMapping("/{id}")
    public Equipement getEquipementById(@Parameter(description = "Identifiant de l'équipement") @PathVariable("id") Long idEquipement) {
        return equipementService.getEquipementById(idEquipement);
    }

    @Operation(summary = "Créer un équipement")
    @ApiResponses({@ApiResponse(responseCode = "201", description = "Équipement créé"),
            @ApiResponse(responseCode = "400", description = "Libellé vide"),
            @ApiResponse(responseCode = "409", description = "Libellé déjà utilisé")})
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Equipement createEquipement(@RequestBody Equipement equipement) {
        return equipementService.createEquipement(equipement);
    }

    @Operation(summary = "Modifier un équipement")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Équipement modifié"),
            @ApiResponse(responseCode = "400", description = "Libellé vide"),
            @ApiResponse(responseCode = "404", description = "Équipement introuvable")})
    @PutMapping("/{id}")
    public Equipement updateEquipement(@Parameter(description = "Identifiant de l'équipement") @PathVariable("id") Long idEquipement,
            @RequestBody Equipement equipement) {
        return equipementService.updateEquipement(idEquipement, equipement);
    }

    @Operation(summary = "Supprimer un équipement")
    @ApiResponses({@ApiResponse(responseCode = "204", description = "Équipement supprimé"),
            @ApiResponse(responseCode = "404", description = "Équipement introuvable"),
            @ApiResponse(responseCode = "409", description = "Équipement encore associé à un véhicule")})
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEquipement(@Parameter(description = "Identifiant de l'équipement") @PathVariable("id") Long idEquipement) {
        equipementService.deleteEquipement(idEquipement);
    }

    @Operation(summary = "Rechercher des équipements par libellé")
    @ApiResponse(responseCode = "200", description = "Équipements dont le libellé contient le texte")
    @GetMapping("/recherche")
    public List<Equipement> rechercherParLibelle(@Parameter(description = "Libellé ou partie du libellé") @RequestParam String libelle) {
        return equipementService.getAllEquipements().stream()
                .filter(eq -> eq.getLibelle().toLowerCase().contains(libelle.toLowerCase()))
                .toList();
    }

    // ---------------------------------------------------------------- DTO statique

    @Operation(summary = "Lister les équipements (DTO)", description = "Liste de EquipementDetailsDTO au lieu des entités Equipement")
    @ApiResponse(responseCode = "200", description = "Liste des EquipementDetailsDTO")
    @GetMapping("/details")
    public List<EquipementDetailsDTO> getAllDetails() {
        return equipementService.getDetailsEquipements();
    }

    @Operation(summary = "Détails d'un équipement (DTO)", description = "Retourne un EquipementDetailsDTO au lieu de l'entité Equipement")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Détails trouvés"),
            @ApiResponse(responseCode = "404", description = "Introuvable")})
    @GetMapping("/{id}/details")
    public EquipementDetailsDTO getDetails(@Parameter(description = "Identifiant") @PathVariable("id") Long idEquipement) {
        return equipementService.getDetailsEquipement(idEquipement);
    }
}
