package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.autoloc.domain.ModePaiement;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.service.IPaiementService;
import tn.esprit.autoloc.web.dto.PaiementDetailsDTO;

import java.util.List;

/**
 * Lecture seule : un paiement se crée, se modifie et se supprime à travers son Contrat
 * (composition). POST / PUT / DELETE sur /api/paiements renvoient donc 405 Method Not Allowed.
 */
@Tag(name = "Paiements", description = "Consultation des paiements (lecture seule : ils sont gérés via le contrat)")
@RestController
@RequestMapping("/paiements")
@RequiredArgsConstructor
public class PaiementRestController {

    private final IPaiementService paiementService;

    @Operation(summary = "Lister tous les paiements")
    @ApiResponse(responseCode = "200", description = "Liste des paiements")
    @GetMapping
    public List<Paiement> getAllPaiements() {
        return paiementService.getAllPaiements();
    }

    @Operation(summary = "Consulter un paiement")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Paiement trouvé"),
            @ApiResponse(responseCode = "404", description = "Paiement introuvable")})
    @GetMapping("/{id}")
    public Paiement getPaiementById(@Parameter(description = "Identifiant du paiement") @PathVariable("id") Long idPaiement) {
        return paiementService.getPaiementById(idPaiement);
    }

    @Operation(summary = "Lister les paiements par mode de paiement")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Paiements de ce mode"),
            @ApiResponse(responseCode = "400", description = "Mode de paiement inconnu")})
    @GetMapping("/mode/{mode}")
    public List<Paiement> getPaiementsParMode(@Parameter(description = "CARTE, ESPECES, VIREMENT ou WALLET") @PathVariable ModePaiement mode) {
        return paiementService.getAllPaiements().stream()
                .filter(p -> p.getModePaiement() == mode)
                .toList();
    }

    // ---------------------------------------------------------------- DTO statique

    @Operation(summary = "Lister les paiements (DTO)", description = "Liste de PaiementDetailsDTO au lieu des entités Paiement")
    @ApiResponse(responseCode = "200", description = "Liste des PaiementDetailsDTO")
    @GetMapping("/details")
    public List<PaiementDetailsDTO> getAllDetails() {
        return paiementService.getDetailsPaiements();
    }

    @Operation(summary = "Détails d'un paiement (DTO)", description = "Retourne un PaiementDetailsDTO au lieu de l'entité Paiement")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Détails trouvés"),
            @ApiResponse(responseCode = "404", description = "Introuvable")})
    @GetMapping("/{id}/details")
    public PaiementDetailsDTO getDetails(@Parameter(description = "Identifiant") @PathVariable("id") Long idPaiement) {
        return paiementService.getDetailsPaiement(idPaiement);
    }
}
