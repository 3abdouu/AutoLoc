package tn.esprit.autoloc.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.service.IContratService;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ContratServiceImpl implements IContratService {

    private final IContratRepository contratRepository;

    @Override
    public Contrat createContrat(Contrat contrat) {
        Regles.sansIdentifiant(contrat.getIdContrat());
        valider(contrat);
        Regles.obligatoire(contrat.getReservation(), "reservation");
        // composition : les paiements fournis dans le JSON sont persistés en cascade (PERSIST)
        List<Paiement> paiements = contrat.getPaiements() == null ? new ArrayList<>() : contrat.getPaiements();
        contrat.setPaiements(new ArrayList<>());
        for (Paiement paiement : paiements) {
            Regles.sansIdentifiant(paiement.getIdPaiement());
            Regles.positifOuNul(paiement.getMontant(), "paiements.montant");
            Regles.obligatoire(paiement.getModePaiement(), "paiements.modePaiement");
            if (paiement.getDatePaiement() == null) {
                paiement.setDatePaiement(LocalDate.now());
            }
            contrat.addPaiement(paiement);
        }
        return contratRepository.save(contrat);
    }

    @Override
    public Contrat getContratById(Long idContrat) {
        return contratRepository.findById(idContrat)
                .orElseThrow(() -> new ResourceNotFoundException("Contrat", idContrat));
    }

    @Override
    public Contrat updateContrat(Long idContrat, Contrat contrat) {
        Contrat existant = getContratById(idContrat);
        valider(contrat);
        // on ne recopie que les attributs modifiables : les paiements et la réservation sont conservés
        existant.setDateSignature(contrat.getDateSignature());
        existant.setMontantTotal(contrat.getMontantTotal());
        existant.setValide(contrat.isValide());
        return contratRepository.save(existant);
    }

    @Override
    public void deleteContrat(Long idContrat) {
        // cascade REMOVE : les paiements du contrat sont supprimés avec lui
        contratRepository.delete(getContratById(idContrat));
    }

    @Override
    public List<Contrat> getAllContrats() {
        return contratRepository.findAll();
    }

    private void valider(Contrat contrat) {
        Regles.obligatoire(contrat.getDateSignature(), "dateSignature");
        Regles.positifOuNul(contrat.getMontantTotal(), "montantTotal");
    }
}
