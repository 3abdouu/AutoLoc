package tn.esprit.autoloc.web.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ContratDetailsDTO {
    private String dateSignature;
    private String montantTotal;
    private String etat;
    private String client;
    private String vehicule;
    private String periode;
    private int nombrePaiements;
}
