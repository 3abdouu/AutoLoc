package tn.esprit.autoloc.service.location.paiement;

import tn.esprit.autoloc.domain.ModePaiement;
import tn.esprit.autoloc.domain.Paiement;

import java.math.BigDecimal;

/** Choisit le bon mode de paiement et paie. */
public interface IPaiementProcessor {

    Paiement payer(ModePaiement mode, BigDecimal montant);
}
