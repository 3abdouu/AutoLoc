package tn.esprit.autoloc.web.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ReservationDetailsDTO {
    private String dateDebut;
    private String dateFin;
    private String statut;
    private String client;
    private String vehicule;
}
