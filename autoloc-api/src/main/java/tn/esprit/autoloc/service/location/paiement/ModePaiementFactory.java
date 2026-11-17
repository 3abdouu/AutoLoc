package tn.esprit.autoloc.service.location.paiement;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.ModePaiement;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Atelier 7 (mission 2) — patron Factory : un seul endroit sait quel objet correspond à quel mode.
 * Spring fabrique les stratégies (@Component) et les injecte toutes ici sous forme de List ;
 * plus personne ne fait de "new PaiementCarte()" ni ne reconstruit la table.
 */
@Component
public class ModePaiementFactory {

    private final Map<ModePaiement, IModePaiementStrategy> strategies = new EnumMap<>(ModePaiement.class);

    public ModePaiementFactory(List<IModePaiementStrategy> strategies) {
        strategies.forEach(s -> this.strategies.put(s.mode(), s));
    }

    public IModePaiementStrategy strategie(ModePaiement mode) {
        IModePaiementStrategy strategie = mode == null ? null : strategies.get(mode);
        if (strategie == null) {
            throw new IllegalArgumentException("Mode de paiement non pris en charge : " + mode);
        }
        return strategie;
    }

    public Optional<IRemboursable> remboursable(ModePaiement mode) {
        return strategie(mode) instanceof IRemboursable r ? Optional.of(r) : Optional.empty();
    }
}
