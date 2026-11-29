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
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.service.IContratService;
import tn.esprit.autoloc.web.dto.ContratDetailsDTO;

import java.util.List;

@Tag(name = "Contrats", description = "Gestion des contrats de location (et de leurs paiements, en cascade)")
@RestController
@RequestMapping("/contrats")
@RequiredArgsConstructor
public class ContratRestController {

    private final IContratService contratService;

    @Operation(summary = "Lister tous les contrats")
    @ApiResponse(responseCode = "200", description = "Liste des contrats, avec leurs paiements")
    @GetMapping
    public List<Contrat> getAllContrats() {
        return contratService.getAllContrats();
    }

    @Operation(summary = "Consulter un contrat")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Contrat trouvé"),
            @ApiResponse(responseCode = "404", description = "Contrat introuvable")})
    @GetMapping("/{id}")
    public Contrat getContratById(@Parameter(description = "Identifiant du contrat") @PathVariable("id") Long idContrat) {
        return contratService.getContratById(idContrat);
    }

    @Operation(summary = "Créer un contrat (et ses paiements)",
            description = "Les paiements fournis dans \"paiements\" sont créés en cascade. Réservation obligatoire : { \"reservation\": {\"idReservation\": 1} }")
    @ApiResponses({@ApiResponse(responseCode = "201", description = "Contrat créé"),
            @ApiResponse(responseCode = "400", description = "Identifiant fourni, montant négatif ou réservation manquante"),
            @ApiResponse(responseCode = "409", description = "La réservation a déjà un contrat")})
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Contrat createContrat(@RequestBody Contrat contrat) {
        return contratService.createContrat(contrat);
    }

    @Operation(summary = "Modifier un contrat", description = "Les paiements existants sont conservés")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Contrat modifié"),
            @ApiResponse(responseCode = "400", description = "Montant total négatif"),
            @ApiResponse(responseCode = "404", description = "Contrat introuvable")})
    @PutMapping("/{id}")
    public Contrat updateContrat(@Parameter(description = "Identifiant du contrat") @PathVariable("id") Long idContrat,
            @RequestBody Contrat contrat) {
        return contratService.updateContrat(idContrat, contrat);
    }

    @Operation(summary = "Supprimer un contrat", description = "Ses paiements sont supprimés en cascade")
    @ApiResponses({@ApiResponse(responseCode = "204", description = "Contrat supprimé"),
            @ApiResponse(responseCode = "404", description = "Contrat introuvable")})
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteContrat(@Parameter(description = "Identifiant du contrat") @PathVariable("id") Long idContrat) {
        contratService.deleteContrat(idContrat);
    }

    @Operation(summary = "Filtrer les contrats par validité")
    @ApiResponse(responseCode = "200", description = "Contrats valides (ou non)")
    @GetMapping("/filtre")
    public List<Contrat> getContratsParValidite(@Parameter(description = "true ou false") @RequestParam(defaultValue = "true") boolean valide) {
        return contratService.getAllContrats().stream()
                .filter(c -> c.isValide() == valide)
                .toList();
    }

    @Operation(summary = "Valider un contrat")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Contrat validé"),
            @ApiResponse(responseCode = "404", description = "Contrat introuvable")})
    @PatchMapping("/{id}/valider")
    public Contrat validerContrat(@Parameter(description = "Identifiant du contrat") @PathVariable("id") Long idContrat) {
        Contrat contrat = contratService.getContratById(idContrat);
        contrat.setValide(true);
        return contratService.updateContrat(idContrat, contrat);
    }

    // ---------------------------------------------------------------- Atelier 8

    @Operation(summary = "Ajouter un paiement à un contrat")
    @ApiResponses({@ApiResponse(responseCode = "201", description = "Paiement ajouté (contrat renvoyé avec tous ses paiements)"),
            @ApiResponse(responseCode = "400", description = "Paiement invalide (montant négatif, mode manquant, identifiant fourni)"),
            @ApiResponse(responseCode = "404", description = "Contrat introuvable")})
    @PostMapping("/{id}/paiements")
    @ResponseStatus(HttpStatus.CREATED)
    public Contrat ajouterPaiement(@Parameter(description = "Identifiant du contrat") @PathVariable("id") Long idContrat,
            @RequestBody Paiement paiement) {
        return contratService.ajouterPaiement(idContrat, paiement);
    }

    @Operation(summary = "Retirer un paiement d'un contrat", description = "Composition : le paiement retiré est supprimé (orphanRemoval)")
    @ApiResponses({@ApiResponse(responseCode = "204", description = "Paiement retiré et supprimé"),
            @ApiResponse(responseCode = "400", description = "Le paiement n'appartient pas à ce contrat"),
            @ApiResponse(responseCode = "404", description = "Contrat ou paiement introuvable")})
    @DeleteMapping("/{id}/paiements/{idPaiement}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void retirerPaiement(@Parameter(description = "Identifiant du contrat") @PathVariable("id") Long idContrat,
            @Parameter(description = "Identifiant du paiement") @PathVariable Long idPaiement) {
        contratService.retirerPaiement(idContrat, idPaiement);
    }

    // ---------------------------------------------------------------- DTO statique

    @Operation(summary = "Lister les contrats (DTO)", description = "Liste de ContratDetailsDTO au lieu des entités Contrat")
    @ApiResponse(responseCode = "200", description = "Liste des ContratDetailsDTO")
    @GetMapping("/details")
    public List<ContratDetailsDTO> getAllDetails() {
        return contratService.getDetailsContrats();
    }

    @Operation(summary = "Détails d'un contrat (DTO)", description = "Retourne un ContratDetailsDTO au lieu de l'entité Contrat")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Détails trouvés"),
            @ApiResponse(responseCode = "404", description = "Introuvable")})
    @GetMapping("/{id}/details")
    public ContratDetailsDTO getDetails(@Parameter(description = "Identifiant") @PathVariable("id") Long idContrat) {
        return contratService.getDetailsContrat(idContrat);
    }
}
