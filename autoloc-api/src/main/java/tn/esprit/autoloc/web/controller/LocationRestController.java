package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.ModePaiement;
import tn.esprit.autoloc.service.IReservationService;
import tn.esprit.autoloc.service.location.IConfirmationReservationService;
import tn.esprit.autoloc.service.location.ITarificationService;

import java.math.BigDecimal;

/**
 * Ateliers 6 et 7 : expose le simulateur de prix (tarification seule) et la confirmation
 * d'une réservation (disponibilité, tarif, paiement, contrat, événement).
 */
@Tag(name = "Locations", description = "Simulateur de prix et confirmation des réservations (Ateliers 6-7)")
@RestController
@RequestMapping("/locations")
@RequiredArgsConstructor
public class LocationRestController {

    private final IReservationService reservationService;
    private final ITarificationService tarificationService;
    private final IConfirmationReservationService confirmationService;

    public record SimulationPrix(Long idReservation, String codePromo, BigDecimal montant) {
    }

    @Operation(summary = "Calculer le prix d'une réservation",
            description = "Même calcul qu'à la confirmation, mais sans réserver, sans payer et sans notifier")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Montant calculé (hors frais de paiement)"),
            @ApiResponse(responseCode = "400", description = "Code promo inconnu"),
            @ApiResponse(responseCode = "404", description = "Réservation introuvable")})
    @GetMapping("/simulation")
    public SimulationPrix simuler(@Parameter(description = "Identifiant de la réservation") @RequestParam Long idReservation,
            @Parameter(description = "BIENVENUE, ETE10, RENTREE...") @RequestParam(required = false) String codePromo) {
        BigDecimal montant = tarificationService.calculerMontant(reservationService.getReservationById(idReservation), codePromo);
        return new SimulationPrix(idReservation, codePromo, montant);
    }

    @Operation(summary = "Confirmer une réservation",
            description = "Vérifie la disponibilité, calcule le prix, paie, crée le contrat puis prévient les abonnés (client, comptable, statistiques, audit)")
    @ApiResponses({@ApiResponse(responseCode = "201", description = "Contrat créé avec son paiement"),
            @ApiResponse(responseCode = "400", description = "Déjà confirmée, annulée, véhicule indisponible, code promo ou canal inconnu"),
            @ApiResponse(responseCode = "404", description = "Réservation introuvable")})
    @PostMapping("/confirmation")
    @ResponseStatus(HttpStatus.CREATED)
    public Contrat confirmer(@Parameter(description = "Identifiant de la réservation") @RequestParam Long idReservation,
            @Parameter(description = "CARTE, VIREMENT, ESPECES ou WALLET") @RequestParam ModePaiement modePaiement,
            @Parameter(description = "Code promo (facultatif)") @RequestParam(required = false) String codePromo,
            @Parameter(description = "EMAIL, SMS ou WHATSAPP (facultatif)") @RequestParam(required = false) String canal) {
        return confirmationService.confirmer(idReservation, modePaiement, codePromo, canal);
    }
}
