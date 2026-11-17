package tn.esprit.autoloc.service.location.impl;

import org.springframework.stereotype.Service;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.TypeClient;
import tn.esprit.autoloc.service.location.ITarificationService;
import tn.esprit.autoloc.service.location.promo.ICodePromo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Bean singleton partagé par toutes les requêtes : il est SANS ÉTAT (aucun attribut modifié
 * pendant le calcul, tout reste en variables locales). C'est la correction du bug
 * « dernierMontant » de l'Atelier 7 (mission 1).
 */
@Service
public class TarificationServiceImpl implements ITarificationService {

    private static final BigDecimal REMISE_LONGUE_DUREE = new BigDecimal("0.90");
    private static final BigDecimal REMISE_ENTREPRISE = new BigDecimal("0.85");
    private static final BigDecimal REMISE_VIP = new BigDecimal("0.80");

    // rempli une seule fois au démarrage, puis lu seulement : partage sans risque entre threads
    private final Map<String, ICodePromo> codesPromo;

    public TarificationServiceImpl(List<ICodePromo> codesPromo) {
        this.codesPromo = codesPromo.stream()
                .collect(Collectors.toUnmodifiableMap(c -> c.code().toUpperCase(Locale.ROOT), Function.identity()));
    }

    @Override
    public BigDecimal calculerMontant(Reservation reservation, String codePromo) {
        long jours = ChronoUnit.DAYS.between(reservation.getDateDebut(), reservation.getDateFin()) + 1;
        BigDecimal montant = reservation.getVehicule().getTarifJournalier().multiply(BigDecimal.valueOf(jours));
        montant = appliquerRemiseClient(montant, reservation.getClient().getType(), jours);
        montant = appliquerCodePromo(montant, codePromo);
        return montant.max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal appliquerRemiseClient(BigDecimal montant, TypeClient type, long jours) {
        TypeClient typeClient = type == null ? TypeClient.PARTICULIER : type;
        return switch (typeClient) {
            case PARTICULIER -> jours >= 7 ? montant.multiply(REMISE_LONGUE_DUREE) : montant;
            case ENTREPRISE -> montant.multiply(REMISE_ENTREPRISE);
            case VIP -> montant.multiply(REMISE_VIP);
        };
    }

    private BigDecimal appliquerCodePromo(BigDecimal montant, String codePromo) {
        if (codePromo == null || codePromo.isBlank()) {
            return montant;
        }
        ICodePromo promo = codesPromo.get(codePromo.trim().toUpperCase(Locale.ROOT));
        if (promo == null) {
            throw new IllegalArgumentException("Code promo inconnu : " + codePromo);
        }
        return promo.appliquer(montant);
    }
}
