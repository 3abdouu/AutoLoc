package tn.esprit.autoloc.service.location.promo;

import java.math.BigDecimal;

/**
 * Atelier 7 (mission 3) — patron Strategy : une classe par code promo.
 * Ce qui change d'un code à l'autre : son libellé et son calcul (appliquer).
 * Ce qui ne change pas : la tarification qui choisit le code et l'applique.
 * Ajouter un code = ajouter une classe @Component, sans toucher TarificationServiceImpl (OCP).
 */
public interface ICodePromo {

    String code();

    BigDecimal appliquer(BigDecimal montant);
}
