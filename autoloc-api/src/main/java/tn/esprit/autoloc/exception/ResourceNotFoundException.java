package tn.esprit.autoloc.exception;

/**
 * Levée par la couche Service quand une ressource demandée n'existe pas.
 * Traduite en 404 par GlobalExceptionHandler.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public ResourceNotFoundException(String ressource, Long id) {
        super(ressource + " introuvable avec l'identifiant " + id);
    }
}
