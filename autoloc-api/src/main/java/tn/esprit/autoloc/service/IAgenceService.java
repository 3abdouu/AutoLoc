package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.web.dto.AgenceDetailsDTO;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.domain.Vehicule;

import java.util.List;

public interface IAgenceService {

    Agence createAgence(Agence agence);

    Agence getAgenceById(Long idAgence);

    Agence updateAgence(Long idAgence, Agence agence);

    void deleteAgence(Long idAgence);

    List<Agence> getAllAgences();

    // ---- Atelier 8 : affectations Agence 1 --- * Employe ----

    Employe affecterEmploye(Long idAgence, Long idEmploye);

    Employe desaffecterEmploye(Long idAgence, Long idEmploye);

    List<Employe> getEmployes(Long idAgence);

    // ---- Atelier 8 (complémentaire) : Agence 1 --- * Vehicule ----

    /** Crée un véhicule et l'affecte directement à l'agence, en une seule opération. */
    Vehicule ajouterVehicule(Long idAgence, Vehicule vehicule);

    Vehicule affecterVehicule(Long idAgence, Long idVehicule);

    Vehicule desaffecterVehicule(Long idAgence, Long idVehicule);

    // DTO statique : conversion manuelle Entité -> DTO
    AgenceDetailsDTO getDetailsAgence(Long idAgence);

    List<AgenceDetailsDTO> getDetailsAgences();
}
