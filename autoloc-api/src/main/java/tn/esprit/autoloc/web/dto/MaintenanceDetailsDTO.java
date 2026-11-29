package tn.esprit.autoloc.web.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class MaintenanceDetailsDTO {
    private String dateDebut; // "dd/MM/yyyy"
    private String dateFin; // "dd/MM/yyyy" ou "En cours"
    private String description;
    private String vehicule; // "Marque Modèle (immatriculation)"
}
