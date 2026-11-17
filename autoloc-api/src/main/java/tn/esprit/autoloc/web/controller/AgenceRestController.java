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
import tn.esprit.autoloc.service.IAgenceService;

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
}
