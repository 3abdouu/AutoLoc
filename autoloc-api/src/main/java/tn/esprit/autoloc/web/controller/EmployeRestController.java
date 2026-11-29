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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.domain.RoleEmploye;
import tn.esprit.autoloc.service.IEmployeService;
import tn.esprit.autoloc.web.dto.EmployeDetailsDTO;

import java.util.List;

@Tag(name = "Employés", description = "Gestion des employés d'agence")
@RestController
@RequestMapping("/employes")
@RequiredArgsConstructor
public class EmployeRestController {

    private final IEmployeService employeService;

    @Operation(summary = "Lister tous les employés")
    @ApiResponse(responseCode = "200", description = "Liste des employés")
    @GetMapping
    public List<Employe> getAllEmployes() {
        return employeService.getAllEmployes();
    }

    @Operation(summary = "Consulter un employé")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Employé trouvé"),
            @ApiResponse(responseCode = "404", description = "Employé introuvable")})
    @GetMapping("/{id}")
    public Employe getEmployeById(@Parameter(description = "Identifiant de l'employé") @PathVariable("id") Long idEmploye) {
        return employeService.getEmployeById(idEmploye);
    }

    @Operation(summary = "Créer un employé", description = "Agence en corps imbriqué : { \"agence\": {\"idAgence\": 1} }")
    @ApiResponses({@ApiResponse(responseCode = "201", description = "Employé créé"),
            @ApiResponse(responseCode = "400", description = "Nom, prénom, rôle ou agence manquant")})
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Employe createEmploye(@RequestBody Employe employe) {
        return employeService.createEmploye(employe);
    }

    @Operation(summary = "Modifier un employé")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Employé modifié"),
            @ApiResponse(responseCode = "400", description = "Nom, prénom, rôle ou agence manquant"),
            @ApiResponse(responseCode = "404", description = "Employé introuvable")})
    @PutMapping("/{id}")
    public Employe updateEmploye(@Parameter(description = "Identifiant de l'employé") @PathVariable("id") Long idEmploye,
            @RequestBody Employe employe) {
        return employeService.updateEmploye(idEmploye, employe);
    }

    @Operation(summary = "Supprimer un employé")
    @ApiResponses({@ApiResponse(responseCode = "204", description = "Employé supprimé"),
            @ApiResponse(responseCode = "404", description = "Employé introuvable")})
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEmploye(@Parameter(description = "Identifiant de l'employé") @PathVariable("id") Long idEmploye) {
        employeService.deleteEmploye(idEmploye);
    }

    @Operation(summary = "Lister les employés par rôle")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Employés ayant ce rôle"),
            @ApiResponse(responseCode = "400", description = "Rôle inconnu")})
    @GetMapping("/role/{role}")
    public List<Employe> getEmployesParRole(@Parameter(description = "AGENT ou MANAGER") @PathVariable RoleEmploye role) {
        return employeService.getAllEmployes().stream()
                .filter(emp -> emp.getRole() == role)
                .toList();
    }

    // ---------------------------------------------------------------- DTO statique

    @Operation(summary = "Lister les employés (DTO)", description = "Liste de EmployeDetailsDTO au lieu des entités Employe")
    @ApiResponse(responseCode = "200", description = "Liste des EmployeDetailsDTO")
    @GetMapping("/details")
    public List<EmployeDetailsDTO> getAllDetails() {
        return employeService.getDetailsEmployes();
    }

    @Operation(summary = "Détails d'un employé (DTO)", description = "Retourne un EmployeDetailsDTO au lieu de l'entité Employe")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Détails trouvés"),
            @ApiResponse(responseCode = "404", description = "Introuvable")})
    @GetMapping("/{id}/details")
    public EmployeDetailsDTO getDetails(@Parameter(description = "Identifiant") @PathVariable("id") Long idEmploye) {
        return employeService.getDetailsEmploye(idEmploye);
    }
}
