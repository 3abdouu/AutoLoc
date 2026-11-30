package tn.esprit.autoloc.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IEquipementRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.service.IVehiculeService;
import tn.esprit.autoloc.web.dto.VehiculeDTO;
import tn.esprit.autoloc.web.dto.VehiculeDetailsDTO;
import tn.esprit.autoloc.web.dto.VehiculeMapper;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class VehiculeServiceImpl implements IVehiculeService {

    private final IVehiculeRepository vehiculeRepository;
    private final IEquipementRepository equipementRepository;
    private final IAgenceRepository agenceRepository;
    private final VehiculeMapper vehiculeMapper;

    @Override
    @Transactional
    public Vehicule createVehicule(Vehicule vehicule) {
        Regles.sansIdentifiant(vehicule.getIdVehicule());
        valider(vehicule);
        return vehiculeRepository.save(vehicule);
    }

    @Override
    @Transactional(readOnly = true)
    public Vehicule getVehiculeById(Long idVehicule) {
        return vehiculeRepository.findById(idVehicule)
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule", idVehicule));
    }

    @Override
    @Transactional
    public Vehicule updateVehicule(Long idVehicule, Vehicule vehicule) {
        Vehicule existant = getVehiculeById(idVehicule);
        valider(vehicule);
        // attributs simples seulement : l'agence et les équipements se gèrent par
        // transfererVehicule / affecterEquipement / desaffecterEquipement (Atelier 8)
        existant.setImmatriculation(vehicule.getImmatriculation());
        existant.setMarque(vehicule.getMarque());
        existant.setModele(vehicule.getModele());
        existant.setCategorie(vehicule.getCategorie());
        existant.setTarifJournalier(vehicule.getTarifJournalier());
        existant.setStatut(vehicule.getStatut());
        return vehiculeRepository.save(existant);
    }

    @Override
    @Transactional
    public void deleteVehicule(Long idVehicule) {
        vehiculeRepository.delete(getVehiculeById(idVehicule));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Vehicule> getAllVehicules() {
        return vehiculeRepository.findAll();
    }

    // ---------------------------------------------------------------- Atelier 8

    @Override
    @Transactional
    public Vehicule affecterEquipement(Long idVehicule, Long idEquipement) {
        Vehicule vehicule = getVehiculeById(idVehicule);
        Equipement equipement = trouverEquipement(idEquipement);
        if (possede(vehicule, idEquipement)) {
            throw new IllegalArgumentException("L'équipement " + idEquipement + " est déjà affecté au véhicule " + idVehicule);
        }
        vehicule.addEquipement(equipement); // INSERT INTO vehicule_equipement au commit
        return vehicule;
    }

    @Override
    @Transactional
    public Vehicule desaffecterEquipement(Long idVehicule, Long idEquipement) {
        Vehicule vehicule = getVehiculeById(idVehicule);
        Equipement equipement = trouverEquipement(idEquipement);
        if (!possede(vehicule, idEquipement)) {
            throw new IllegalArgumentException("L'équipement " + idEquipement + " n'est pas affecté au véhicule " + idVehicule);
        }
        vehicule.removeEquipement(equipement); // DELETE FROM vehicule_equipement : l'équipement est conservé
        return vehicule;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Equipement> getEquipements(Long idVehicule) {
        return List.copyOf(getVehiculeById(idVehicule).getEquipements());
    }

    @Override
    @Transactional
    public Vehicule transfererVehicule(Long idVehicule, Long idAgenceCible) {
        Vehicule vehicule = getVehiculeById(idVehicule);
        Agence cible = agenceRepository.findById(idAgenceCible)
                .orElseThrow(() -> new ResourceNotFoundException("Agence", idAgenceCible));
        if (vehicule.getAgence() != null && Objects.equals(vehicule.getAgence().getIdAgence(), idAgenceCible)) {
            throw new IllegalArgumentException("Le véhicule " + idVehicule + " appartient déjà à l'agence " + idAgenceCible);
        }
        if (vehicule.getAgence() != null) {
            vehicule.getAgence().removeVehicule(vehicule);
        }
        cible.addVehicule(vehicule); // un seul UPDATE vehicule SET agence_id = ? au commit
        return vehicule;
    }

    private boolean possede(Vehicule vehicule, Long idEquipement) {
        return vehicule.getEquipements().stream().anyMatch(e -> Objects.equals(e.getIdEquipement(), idEquipement));
    }

    private Equipement trouverEquipement(Long idEquipement) {
        return equipementRepository.findById(idEquipement)
                .orElseThrow(() -> new ResourceNotFoundException("Équipement", idEquipement));
    }

    private void valider(Vehicule vehicule) {
        Regles.texteObligatoire(vehicule.getImmatriculation(), "immatriculation");
        Regles.texteObligatoire(vehicule.getMarque(), "marque");
        Regles.texteObligatoire(vehicule.getModele(), "modele");
        Regles.obligatoire(vehicule.getCategorie(), "categorie");
        Regles.obligatoire(vehicule.getStatut(), "statut");
        Regles.positifOuNul(vehicule.getTarifJournalier(), "tarifJournalier");
    }

    // ---------------------------------------------------------------- DTO statique

    @Override
    @Transactional(readOnly = true)
    public VehiculeDetailsDTO getDetailsVehicule(Long idVehicule) {
        Vehicule vehicule = getVehiculeById(idVehicule);

        // Conversion Entité -> DTO
        return convertToDto(vehicule);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeDetailsDTO> getDetailsVehicules() {
        return getAllVehicules().stream()
                .map(this::convertToDto)
                .toList();
    }

    private VehiculeDetailsDTO convertToDto(Vehicule vehicule) {
        VehiculeDetailsDTO dto = new VehiculeDetailsDTO();
        dto.setImmatriculation(vehicule.getImmatriculation());
        dto.setDesignation(vehicule.getMarque() + " " + vehicule.getModele());
        dto.setCategorie(vehicule.getCategorie().name());
        dto.setTarifJournalier(vehicule.getTarifJournalier() + " DT/jour");
        dto.setStatut(vehicule.getStatut().name());

        // Relations : on remplace les entités par de simples libellés
        dto.setAgence(vehicule.getAgence() != null ? vehicule.getAgence().getNom() : "Non affecté");
        dto.setEquipements(vehicule.getEquipements().stream()
                .map(Equipement::getLibelle)
                .toList());

        return dto;
    }

    // ---------------------------------------------------------------- DTO avec MapStruct

    @Override
    @Transactional(readOnly = true)
    public VehiculeDTO getVehiculeDto(Long idVehicule) {
        Vehicule vehicule = getVehiculeById(idVehicule);

        // Conversion Entité -> DTO faite par l'implémentation générée par MapStruct
        return vehiculeMapper.toDto(vehicule);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeDTO> getVehiculesDto() {
        return getAllVehicules().stream()
                .map(vehiculeMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeDTO> getVehiculesDtoByCategorie(CategorieVehicule categorie) {
        return vehiculeRepository.findByCategorie(categorie).stream()
                .map(vehiculeMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeDTO> getVehiculesDtoByCategorieAndTarifBetween(CategorieVehicule categorie, BigDecimal min, BigDecimal max) {
        Regles.positifOuNul(min, "min");
        Regles.positifOuNul(max, "max");
        if (min.compareTo(max) > 0) {
            throw new IllegalArgumentException("Le tarif min (" + min + ") doit être inférieur ou égal au tarif max (" + max + ")");
        }
        return vehiculeRepository.findByCategorieAndTarifJournalierBetween(categorie, min, max).stream()
                .map(vehiculeMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeDTO> getVehiculesDtoByCategorieAndNomAgence(CategorieVehicule categorie, String nomAgence) {
        Regles.texteObligatoire(nomAgence, "nomAgence");
        return vehiculeRepository.findByCategorieAndAgence_NomIgnoreCase(categorie, nomAgence.trim()).stream()
                .map(vehiculeMapper::toDto)
                .toList();
    }
}
