package tn.esprit.autoloc.web.dto;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import tn.esprit.autoloc.domain.Vehicule;

@Mapper(componentModel = "spring")
public interface VehiculeMapper {
    @Mapping(source = "immatriculation", target = "immatriculation")
    @Mapping(source = "marque", target = "marque")
    @Mapping(source = "modele", target = "modele")
    @Mapping(source = "categorie", target = "categorie")
    @Mapping(source = "tarifJournalier", target = "tarifJournalier")
    @Mapping(source = "agence.nom", target = "nomAgence")
    VehiculeDTO toDto(Vehicule vehicule);
}
