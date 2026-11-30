package tn.esprit.autoloc.web.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

// DTO généré par MapStruct (voir VehiculeMapper)
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class VehiculeDTO {
    private String immatriculation;
    private String marque;
    private String modele;
    private String categorie;
    private BigDecimal tarifJournalier;
    private String nomAgence;
}
