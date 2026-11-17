package tn.esprit.autoloc.service.location.evenement;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicLong;

/** Statistique pour la direction (compteur thread-safe : le bean est un singleton partagé). */
@Slf4j
@Component
public class StatistiqueListener {

    private final AtomicLong contratsConfirmes = new AtomicLong();

    @EventListener
    public void surContratConfirme(ContratConfirmeEvent event) {
        log.info("[STATISTIQUE] {} contrat(s) confirmé(s) depuis le démarrage", contratsConfirmes.incrementAndGet());
    }

    public long getContratsConfirmes() {
        return contratsConfirmes.get();
    }
}
