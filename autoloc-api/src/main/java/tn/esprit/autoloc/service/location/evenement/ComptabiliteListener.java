package tn.esprit.autoloc.service.location.evenement;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/** Le comptable est prévenu de chaque contrat confirmé. */
@Slf4j
@Component
public class ComptabiliteListener {

    @EventListener
    public void surContratConfirme(ContratConfirmeEvent event) {
        log.info("[COMPTABILITÉ] Contrat {} : {} DT à encaisser", event.contrat().getIdContrat(), event.contrat().getMontantTotal());
    }
}
