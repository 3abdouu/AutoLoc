package tn.esprit.autoloc.web.controller;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

/**
 * Traduit les exceptions levées par les services en réponses HTTP lisibles
 * (corps JSON : statut, message, horodatage). Les contrôleurs ne produisent
 * donc jamais eux-mêmes les codes 400 / 404.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    public record ErreurApi(int statut, String message, LocalDateTime horodatage) {
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErreurApi> introuvable(ResourceNotFoundException ex) {
        return erreur(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErreurApi> requeteInvalide(IllegalArgumentException ex) {
        return erreur(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    // Bean Validation sur un @Valid @RequestBody (ex. @NotBlank / @Size sur Vehicule.immatriculation)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErreurApi> validationEchouee(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + " : " + e.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return erreur(HttpStatus.BAD_REQUEST, message);
    }

    // Bean Validation déclenchée par Hibernate avant l'INSERT / UPDATE
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErreurApi> contrainteViolee(ConstraintViolationException ex) {
        String message = ex.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.joining(", "));
        return erreur(HttpStatus.BAD_REQUEST, message);
    }

    // JSON mal formé, date hors format AAAA-MM-JJ, valeur d'énumération invalide...
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErreurApi> jsonIllisible(HttpMessageNotReadableException ex) {
        return erreur(HttpStatus.BAD_REQUEST, "Corps JSON illisible : " + ex.getMostSpecificCause().getMessage());
    }

    // ex. GET /api/vehicules/categorie/AVION ou /api/contrats/abc
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErreurApi> parametreInvalide(MethodArgumentTypeMismatchException ex) {
        return erreur(HttpStatus.BAD_REQUEST, "Valeur invalide pour le paramètre '" + ex.getName() + "' : " + ex.getValue());
    }

    // ex. POST /api/paiements : la route existe mais pas pour ce verbe (Paiement en lecture seule)
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErreurApi> methodeNonAutorisee(HttpRequestMethodNotSupportedException ex) {
        return erreur(HttpStatus.METHOD_NOT_ALLOWED, "Méthode " + ex.getMethod() + " non autorisée sur cette ressource");
    }

    // contrainte de la base (unicité, ligne encore référencée par une clé étrangère...)
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErreurApi> conflit(DataIntegrityViolationException ex) {
        return erreur(HttpStatus.CONFLICT, "Opération refusée par la base de données : " + ex.getMostSpecificCause().getMessage());
    }

    private ResponseEntity<ErreurApi> erreur(HttpStatus statut, String message) {
        return ResponseEntity.status(statut).body(new ErreurApi(statut.value(), message, LocalDateTime.now()));
    }
}
