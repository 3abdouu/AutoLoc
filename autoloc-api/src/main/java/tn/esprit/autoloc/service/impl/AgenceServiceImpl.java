package tn.esprit.autoloc.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IEmployeRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.service.IAgenceService;
import tn.esprit.autoloc.web.dto.AgenceDetailsDTO;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class AgenceServiceImpl implements IAgenceService {

    private final IAgenceRepository agenceRepository;
    private final IEmployeRepository employeRepository;
    private final IVehiculeRepository vehiculeRepository;

    @Override
    @Transactional
    public Agence createAgence(Agence agence) {
        Regles.sansIdentifiant(agence.getIdAgence());
        valider(agence);
        return agenceRepository.save(agence);
    }

    @Override
    @Transactional(readOnly = true)
    public Agence getAgenceById(Long idAgence) {
        return agenceRepository.findById(idAgence)
                .orElseThrow(() -> new ResourceNotFoundException("Agence", idAgence));
    }

    @Override
    @Transactional
    public Agence updateAgence(Long idAgence, Agence agence) {
        Agence existante = getAgenceById(idAgence);
        valider(agence);
        // on recopie uniquement les attributs modifiables (les listes employes/vehicules ne bougent pas)
        existante.setNom(agence.getNom());
        existante.setVille(agence.getVille());
        existante.setAdresse(agence.getAdresse());
        existante.setTelephone(agence.getTelephone());
        return agenceRepository.save(existante);
    }

    @Override
    @Transactional
    public void deleteAgence(Long idAgence) {
        agenceRepository.delete(getAgenceById(idAgence));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Agence> getAllAgences() {
        return agenceRepository.findAll();
    }

    // ---------------------------------------------------------------- Atelier 8

    @Override
    @Transactional
    public Employe affecterEmploye(Long idAgence, Long idEmploye) {
        Agence agence = getAgenceById(idAgence);
        Employe employe = trouverEmploye(idEmploye);
        if (employe.getAgence() != null) {
            if (Objects.equals(employe.getAgence().getIdAgence(), idAgence)) {
                throw new IllegalArgumentException("L'employé " + idEmploye + " est déjà affecté à l'agence " + idAgence);
            }
            throw new IllegalArgumentException("L'employé " + idEmploye + " est affecté à l'agence "
                    + employe.getAgence().getIdAgence() + " : le désaffecter d'abord");
        }
        agence.addEmploye(employe); // UPDATE employe SET agence_id = ? au commit (dirty checking)
        return employe;
    }

    @Override
    @Transactional
    public Employe desaffecterEmploye(Long idAgence, Long idEmploye) {
        Agence agence = getAgenceById(idAgence);
        Employe employe = trouverEmploye(idEmploye);
        if (employe.getAgence() == null || !Objects.equals(employe.getAgence().getIdAgence(), idAgence)) {
            throw new IllegalArgumentException("L'employé " + idEmploye + " n'est pas affecté à l'agence " + idAgence);
        }
        agence.removeEmploye(employe); // UPDATE employe SET agence_id = NULL : l'employé n'est pas supprimé
        return employe;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Employe> getEmployes(Long idAgence) {
        return List.copyOf(getAgenceById(idAgence).getEmployes()); // collection LAZY chargée dans la transaction
    }

    @Override
    @Transactional
    public Vehicule ajouterVehicule(Long idAgence, Vehicule vehicule) {
        Regles.sansIdentifiant(vehicule.getIdVehicule());
        Regles.texteObligatoire(vehicule.getImmatriculation(), "immatriculation");
        Regles.texteObligatoire(vehicule.getMarque(), "marque");
        Regles.texteObligatoire(vehicule.getModele(), "modele");
        Regles.obligatoire(vehicule.getCategorie(), "categorie");
        Regles.obligatoire(vehicule.getStatut(), "statut");
        Regles.positifOuNul(vehicule.getTarifJournalier(), "tarifJournalier");
        Agence agence = getAgenceById(idAgence);
        agence.addVehicule(vehicule);            // renseigne vehicule.agence et agence.vehicules
        return vehiculeRepository.save(vehicule); // INSERT vehicule avec agence_id
    }

    @Override
    @Transactional
    public Vehicule affecterVehicule(Long idAgence, Long idVehicule) {
        Agence agence = getAgenceById(idAgence);
        Vehicule vehicule = trouverVehicule(idVehicule);
        if (vehicule.getAgence() != null) {
            if (Objects.equals(vehicule.getAgence().getIdAgence(), idAgence)) {
                throw new IllegalArgumentException("Le véhicule " + idVehicule + " est déjà affecté à l'agence " + idAgence);
            }
            throw new IllegalArgumentException("Le véhicule " + idVehicule + " est affecté à l'agence "
                    + vehicule.getAgence().getIdAgence() + " : utiliser le transfert ou le désaffecter d'abord");
        }
        agence.addVehicule(vehicule); // UPDATE vehicule SET agence_id = ?
        return vehicule;
    }

    @Override
    @Transactional
    public Vehicule desaffecterVehicule(Long idAgence, Long idVehicule) {
        Agence agence = getAgenceById(idAgence);
        Vehicule vehicule = trouverVehicule(idVehicule);
        if (vehicule.getAgence() == null || !Objects.equals(vehicule.getAgence().getIdAgence(), idAgence)) {
            throw new IllegalArgumentException("Le véhicule " + idVehicule + " n'est pas affecté à l'agence " + idAgence);
        }
        agence.removeVehicule(vehicule); // UPDATE vehicule SET agence_id = NULL : le véhicule est conservé
        return vehicule;
    }

    private Vehicule trouverVehicule(Long idVehicule) {
        return vehiculeRepository.findById(idVehicule)
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule", idVehicule));
    }

    private Employe trouverEmploye(Long idEmploye) {
        return employeRepository.findById(idEmploye)
                .orElseThrow(() -> new ResourceNotFoundException("Employé", idEmploye));
    }

    private void valider(Agence agence) {
        Regles.texteObligatoire(agence.getNom(), "nom");
        Regles.texteObligatoire(agence.getVille(), "ville");
        Regles.texteObligatoire(agence.getAdresse(), "adresse");
    }

    // ---------------------------------------------------------------- DTO statique

    @Override
    @Transactional(readOnly = true)
    public AgenceDetailsDTO getDetailsAgence(Long idAgence) {
        Agence agence = getAgenceById(idAgence);

        // Conversion Entité -> DTO
        return convertToDto(agence);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AgenceDetailsDTO> getDetailsAgences() {
        return getAllAgences().stream()
                .map(this::convertToDto)
                .toList();
    }

    private AgenceDetailsDTO convertToDto(Agence agence) {
        AgenceDetailsDTO dto = new AgenceDetailsDTO();
        dto.setNom(agence.getNom());
        dto.setVille(agence.getVille());
        dto.setAdresse(agence.getAdresse());
        dto.setTelephone(agence.getTelephone());

        // Relations : on ne renvoie que des compteurs (pas les entités Employe / Vehicule)
        dto.setNombreEmployes(agence.getEmployes().size());
        dto.setNombreVehicules(agence.getVehicules().size());

        return dto;
    }
}
