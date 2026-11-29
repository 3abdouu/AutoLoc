package tn.esprit.autoloc.web.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AgenceDetailsDTO {
    private String nom;
    private String ville;
    private String adresse;
    private String telephone;
    private int nombreEmployes; // taille de la liste employes
    private int nombreVehicules; // taille de la liste vehicules
}
