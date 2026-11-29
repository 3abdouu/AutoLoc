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
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.service.IContratService;
import tn.esprit.autoloc.service.IReservationService;
import tn.esprit.autoloc.web.dto.ReservationDetailsDTO;

import java.util.List;

@Tag(name = "Réservations", description = "Gestion des réservations")
@RestController
@RequestMapping("/reservations")
@RequiredArgsConstructor
public class ReservationRestController {

    private final IReservationService reservationService;
    private final IContratService contratService;

    @Operation(summary = "Lister toutes les réservations")
    @ApiResponse(responseCode = "200", description = "Liste des réservations")
    @GetMapping
    public List<Reservation> getAllReservations() {
        return reservationService.getAllReservations();
    }

    @Operation(summary = "Consulter une réservation")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Réservation trouvée"),
            @ApiResponse(responseCode = "404", description = "Réservation introuvable")})
    @GetMapping("/{id}")
    public Reservation getReservationById(@Parameter(description = "Identifiant de la réservation") @PathVariable("id") Long idReservation) {
        return reservationService.getReservationById(idReservation);
    }

    @Operation(summary = "Créer une réservation",
            description = "Corps : { \"client\": {\"idClient\": 1}, \"vehicule\": {\"idVehicule\": 1}, ... }")
    @ApiResponses({@ApiResponse(responseCode = "201", description = "Réservation créée"),
            @ApiResponse(responseCode = "400", description = "Date de fin antérieure à la date de début, client ou véhicule manquant")})
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Reservation createReservation(@RequestBody Reservation reservation) {
        return reservationService.createReservation(reservation);
    }

    @Operation(summary = "Modifier une réservation")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Réservation modifiée"),
            @ApiResponse(responseCode = "400", description = "Date de fin antérieure à la date de début"),
            @ApiResponse(responseCode = "404", description = "Réservation introuvable")})
    @PutMapping("/{id}")
    public Reservation updateReservation(@Parameter(description = "Identifiant de la réservation") @PathVariable("id") Long idReservation,
            @RequestBody Reservation reservation) {
        return reservationService.updateReservation(idReservation, reservation);
    }

    @Operation(summary = "Supprimer une réservation")
    @ApiResponses({@ApiResponse(responseCode = "204", description = "Réservation supprimée"),
            @ApiResponse(responseCode = "404", description = "Réservation introuvable"),
            @ApiResponse(responseCode = "409", description = "Réservation liée à un contrat")})
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteReservation(@Parameter(description = "Identifiant de la réservation") @PathVariable("id") Long idReservation) {
        reservationService.deleteReservation(idReservation);
    }

    @Operation(summary = "Lister les réservations par statut")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Réservations ayant ce statut"),
            @ApiResponse(responseCode = "400", description = "Statut inconnu")})
    @GetMapping("/statut/{statut}")
    public List<Reservation> getReservationsParStatut(@Parameter(description = "EN_ATTENTE, CONFIRMEE, ANNULEE ou TERMINEE") @PathVariable StatutReservation statut) {
        return reservationService.getAllReservations().stream()
                .filter(r -> r.getStatut() == statut)
                .toList();
    }

    @Operation(summary = "Changer le statut d'une réservation")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Statut modifié"),
            @ApiResponse(responseCode = "404", description = "Réservation introuvable")})
    @PatchMapping("/{id}/statut")
    public Reservation changerStatut(@Parameter(description = "Identifiant de la réservation") @PathVariable("id") Long idReservation,
            @Parameter(description = "Nouveau statut") @RequestParam StatutReservation statut) {
        Reservation reservation = reservationService.getReservationById(idReservation);
        reservation.setStatut(statut);
        return reservationService.updateReservation(idReservation, reservation);
    }

    // ---------------------------------------------------------------- Atelier 8

    @Operation(summary = "Établir le contrat d'une réservation (avec ses paiements)",
            description = "Les paiements du corps sont créés en cascade, dans la même transaction : un paiement invalide annule tout")
    @ApiResponses({@ApiResponse(responseCode = "201", description = "Contrat créé avec ses paiements"),
            @ApiResponse(responseCode = "400", description = "La réservation a déjà un contrat, ou contrat/paiement invalide (rien n'est enregistré)"),
            @ApiResponse(responseCode = "404", description = "Réservation introuvable")})
    @PostMapping("/{id}/contrat")
    @ResponseStatus(HttpStatus.CREATED)
    public Contrat creerContrat(@Parameter(description = "Identifiant de la réservation") @PathVariable("id") Long idReservation,
            @RequestBody Contrat contrat) {
        return contratService.creerContrat(idReservation, contrat);
    }

    @Operation(summary = "Créer une réservation pour un client et un véhicule donnés")
    @ApiResponses({@ApiResponse(responseCode = "201", description = "Réservation créée"),
            @ApiResponse(responseCode = "400", description = "Dates manquantes ou date de fin antérieure"),
            @ApiResponse(responseCode = "404", description = "Client ou véhicule introuvable")})
    @PostMapping("/client/{idClient}/vehicule/{idVehicule}")
    @ResponseStatus(HttpStatus.CREATED)
    public Reservation creerReservation(@Parameter(description = "Identifiant du client") @PathVariable Long idClient,
            @Parameter(description = "Identifiant du véhicule") @PathVariable Long idVehicule,
            @RequestBody Reservation reservation) {
        return reservationService.creerReservation(idClient, idVehicule, reservation);
    }

    // ---------------------------------------------------------------- DTO statique

    @Operation(summary = "Lister les réservations (DTO)",
            description = "Liste de ReservationDetailsDTO : dates dd/MM/yyyy, client et véhicule résumés, sans identifiants")
    @ApiResponse(responseCode = "200", description = "Liste des réservations")
    @GetMapping("/details")
    public List<ReservationDetailsDTO> getAllDetails() {
        return reservationService.getDetailsReservations();
    }

    @Operation(summary = "Détails d'une réservation (DTO)",
            description = "Retourne un ReservationDetailsDTO au lieu de l'entité Reservation")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Détails de la réservation"),
            @ApiResponse(responseCode = "404", description = "Réservation introuvable")})
    @GetMapping("/{id}/details")
    public ReservationDetailsDTO getDetails(@Parameter(description = "Identifiant de la réservation") @PathVariable("id") Long idReservation) {
        return reservationService.getDetailsReservation(idReservation);
    }
}
