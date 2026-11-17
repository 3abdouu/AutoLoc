package tn.esprit.autoloc.service.location.paiement;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.ModePaiement;


import java.math.BigDecimal;
import java.time.Clock;

@Slf4j
@Component
public class PaiementEspeces extends ModePaiementAbstrait {

    public PaiementEspeces(Clock clock) {
        super(clock);
    }

    @Override
    public ModePaiement mode() {
        return ModePaiement.ESPECES;
    }


    @Override
    protected void executer(BigDecimal montant) {
        log.info("Encaissement en espèces à l'agence : {} DT", montant);
    }

}
