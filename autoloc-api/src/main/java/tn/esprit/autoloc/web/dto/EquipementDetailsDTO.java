package tn.esprit.autoloc.web.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class EquipementDetailsDTO {
    private String libelle;
    private int nombreVehicules; // nombre de véhicules équipés
}
