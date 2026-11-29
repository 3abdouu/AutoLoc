package tn.esprit.autoloc.web.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class VehiculeDetailsDTO {
    private String immatriculation;
    private String designation;
    private String categorie;
    private String tarifJournalier;
    private String statut;
    private String agence;
    private List<String> equipements;
}
