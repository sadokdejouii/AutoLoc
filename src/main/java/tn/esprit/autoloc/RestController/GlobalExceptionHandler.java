package tn.esprit.autoloc.RestController;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import tn.esprit.autoloc.Exception.ResourceNotFoundException;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final ZoneId ZONE_TUNIS = ZoneId.of("Africa/Tunis");

    // 404 : ressource introuvable (id inexistant)
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(
            ResourceNotFoundException ex) {

        return construireReponse(HttpStatus.NOT_FOUND, ex.getMessage(), null);
    }

    // 400 : regle metier non respectee (methodes verifier() des services)
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleBadRequest(
            IllegalArgumentException ex) {

        return construireReponse(HttpStatus.BAD_REQUEST, ex.getMessage(), null);
    }

    // 400 : un DTO annote @Valid ne respecte pas ses contraintes (@NotBlank, @Email, ...)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(
            MethodArgumentNotValidException ex) {

        // champ -> message (LinkedHashMap : garde l'ordre des erreurs)
        Map<String, String> erreurs = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(err ->
                // si un champ a plusieurs erreurs, on les concatene
                erreurs.merge(err.getField(), err.getDefaultMessage(),
                        (ancien, nouveau) -> ancien + " ; " + nouveau));

        return construireReponse(HttpStatus.BAD_REQUEST, "Données invalides", erreurs);
    }

    // 400 : JSON mal forme ou valeur impossible a convertir (ex. role = "DIRECTEUR", date "2026-13-45")
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> handleJsonIllisible(
            HttpMessageNotReadableException ex) {

        return construireReponse(HttpStatus.BAD_REQUEST,
                "Corps de la requête illisible : JSON mal formé ou valeur invalide (enum, date, nombre)",
                null);
    }

    // 400 : parametre de recherche obligatoire absent (ex. GET /vehicules/recherche/marque sans ?marque=)
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<Map<String, Object>> handleParametreManquant(
            MissingServletRequestParameterException ex) {

        return construireReponse(HttpStatus.BAD_REQUEST,
                "Paramètre obligatoire manquant : " + ex.getParameterName(), null);
    }

    // 400 : parametre de mauvais type (ex. ?date=hier au lieu de 2026-12-10, ?tarif=abc)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, Object>> handleMauvaisType(
            MethodArgumentTypeMismatchException ex) {

        return construireReponse(HttpStatus.BAD_REQUEST,
                "Valeur invalide pour le paramètre '" + ex.getName() + "' : " + ex.getValue(), null);
    }

    // Format commun de toutes les reponses d'erreur de l'API
    private ResponseEntity<Map<String, Object>> construireReponse(
            HttpStatus statut, String message, Map<String, String> erreurs) {

        Map<String, Object> corps = new LinkedHashMap<>();
        corps.put("statut", statut.value());
        corps.put("message", message);
        if (erreurs != null) {
            corps.put("erreurs", erreurs);
        }
        corps.put("horodatage", LocalDateTime.now(ZONE_TUNIS).toString());

        return ResponseEntity.status(statut).body(corps);
    }
}
