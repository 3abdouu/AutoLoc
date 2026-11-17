package tn.esprit.autoloc.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IEmployeRepository;
import tn.esprit.autoloc.service.IEmployeService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EmployeServiceImpl implements IEmployeService {

    private final IEmployeRepository employeRepository;

    @Override
    @Transactional
    public Employe createEmploye(Employe employe) {
        Regles.sansIdentifiant(employe.getIdEmploye());
        valider(employe);
        return employeRepository.save(employe);
    }

    @Override
    @Transactional(readOnly = true)
    public Employe getEmployeById(Long idEmploye) {
        return employeRepository.findById(idEmploye)
                .orElseThrow(() -> new ResourceNotFoundException("Employé", idEmploye));
    }

    @Override
    @Transactional
    public Employe updateEmploye(Long idEmploye, Employe employe) {
        Employe existant = getEmployeById(idEmploye);
        valider(employe);
        existant.setNom(employe.getNom());
        existant.setPrenom(employe.getPrenom());
        existant.setRole(employe.getRole());
        // l'agence se gère par affecterEmploye / desaffecterEmploye (Atelier 8)
        return employeRepository.save(existant);
    }

    @Override
    @Transactional
    public void deleteEmploye(Long idEmploye) {
        employeRepository.delete(getEmployeById(idEmploye));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Employe> getAllEmployes() {
        return employeRepository.findAll();
    }

    private void valider(Employe employe) {
        Regles.texteObligatoire(employe.getNom(), "nom");
        Regles.texteObligatoire(employe.getPrenom(), "prenom");
        Regles.obligatoire(employe.getRole(), "role");
    }
}
