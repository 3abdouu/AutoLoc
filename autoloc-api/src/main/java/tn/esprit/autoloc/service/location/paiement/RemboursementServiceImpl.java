package tn.esprit.autoloc.service.location.paiement;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.domain.Paiement;

@Service
@RequiredArgsConstructor
public class RemboursementServiceImpl implements IRemboursementService {

    private final ModePaiementFactory modePaiementFactory;

    @Override
    public void rembourser(Paiement paiement) {
        modePaiementFactory.remboursable(paiement.getModePaiement())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Remboursement impossible pour le mode " + paiement.getModePaiement()))
                .rembourser(paiement);
    }
}
