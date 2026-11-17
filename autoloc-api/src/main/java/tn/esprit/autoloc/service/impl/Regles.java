package tn.esprit.autoloc.service.impl;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Règles de validation communes aux services : chaque violation lève une
 * IllegalArgumentException, traduite en 400 par GlobalExceptionHandler.
 */
final class Regles {

    private Regles() {
    }

    static void sansIdentifiant(Object id) {
        if (id != null) {
            throw new IllegalArgumentException("L'identifiant est généré par la base : ne pas le fournir à la création");
        }
    }

    static void texteObligatoire(String valeur, String champ) {
        if (valeur == null || valeur.isBlank()) {
            throw new IllegalArgumentException("Le champ '" + champ + "' est obligatoire");
        }
    }

    static void obligatoire(Object valeur, String champ) {
        if (valeur == null) {
            throw new IllegalArgumentException("Le champ '" + champ + "' est obligatoire");
        }
    }

    static void positifOuNul(BigDecimal valeur, String champ) {
        obligatoire(valeur, champ);
        if (valeur.signum() < 0) {
            throw new IllegalArgumentException("Le champ '" + champ + "' ne peut pas être négatif");
        }
    }

    static void finApresDebut(LocalDate debut, LocalDate fin) {
        if (debut != null && fin != null && fin.isBefore(debut)) {
            throw new IllegalArgumentException("La date de fin ne peut pas être antérieure à la date de début");
        }
    }
}
