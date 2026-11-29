package tn.esprit.autoloc.web.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class EmployeDetailsDTO {
    private String nomComplet;
    private String role;
    private String agence; // nom de l'agence ou "Non affecté"
}
