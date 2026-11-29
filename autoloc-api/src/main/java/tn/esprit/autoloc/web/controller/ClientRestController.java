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
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.web.dto.ClientDetailsDTO;
import tn.esprit.autoloc.service.IClientService;

import java.util.List;

@Tag(name = "Clients", description = "Gestion des clients")
@RestController
@RequestMapping("/clients")
@RequiredArgsConstructor
public class ClientRestController {

    private final IClientService clientService;

    @Operation(summary = "Lister tous les clients")
    @ApiResponse(responseCode = "200", description = "Liste des clients")
    @GetMapping
    public List<Client> getAllClients() {
        return clientService.getAllClients();
    }

    @Operation(summary = "Consulter un client")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Client trouvé"),
            @ApiResponse(responseCode = "404", description = "Client introuvable")})
    @GetMapping("/{id}")
    public Client getClientById(@Parameter(description = "Identifiant du client") @PathVariable("id") Long idClient) {
        return clientService.getClientById(idClient);
    }

    @Operation(summary = "Créer un client")
    @ApiResponses({@ApiResponse(responseCode = "201", description = "Client créé"),
            @ApiResponse(responseCode = "400", description = "Attribut d'identification vide (nom, email, permis...)"),
            @ApiResponse(responseCode = "409", description = "Email ou numéro de permis déjà utilisé")})
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Client createClient(@RequestBody Client client) {
        return clientService.createClient(client);
    }

    @Operation(summary = "Modifier un client")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Client modifié"),
            @ApiResponse(responseCode = "400", description = "Attribut d'identification vide"),
            @ApiResponse(responseCode = "404", description = "Client introuvable")})
    @PutMapping("/{id}")
    public Client updateClient(@Parameter(description = "Identifiant du client") @PathVariable("id") Long idClient,
            @RequestBody Client client) {
        return clientService.updateClient(idClient, client);
    }

    @Operation(summary = "Supprimer un client")
    @ApiResponses({@ApiResponse(responseCode = "204", description = "Client supprimé"),
            @ApiResponse(responseCode = "404", description = "Client introuvable"),
            @ApiResponse(responseCode = "409", description = "Client encore référencé par des réservations")})
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteClient(@Parameter(description = "Identifiant du client") @PathVariable("id") Long idClient) {
        clientService.deleteClient(idClient);
    }

    @Operation(summary = "Rechercher des clients par nom")
    @ApiResponse(responseCode = "200", description = "Clients dont le nom contient le texte")
    @GetMapping("/recherche")
    public List<Client> rechercherParNom(@Parameter(description = "Nom ou partie du nom") @RequestParam String nom) {
        return clientService.getAllClients().stream()
                .filter(c -> c.getNom().toLowerCase().contains(nom.toLowerCase()))
                .toList();
    }

    // ---------------------------------------------------------------- DTO statique

    @Operation(summary = "Lister les clients (DTO)", description = "Liste de ClientDetailsDTO au lieu des entités Client")
    @ApiResponse(responseCode = "200", description = "Liste des ClientDetailsDTO")
    @GetMapping("/details")
    public List<ClientDetailsDTO> getAllDetails() {
        return clientService.getDetailsClients();
    }

    @Operation(summary = "Détails d'un client (DTO)",
            description = "Retourne un ClientDetailsDTO : sans idClient, numPermis ni téléphone, date au format dd/MM/yyyy")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Détails du client"),
            @ApiResponse(responseCode = "404", description = "Client introuvable")})
    @GetMapping("/{id}/details")
    public ClientDetailsDTO getDetails(@Parameter(description = "Identifiant du client") @PathVariable("id") Long idClient) {
        return clientService.getDetailsClient(idClient);
    }
}
