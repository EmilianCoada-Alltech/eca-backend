package fr.alltech.eca.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

/**
 * Centralise la gestion des exceptions levées par les contrôleurs REST
 * et définit les réponses HTTP associées.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Gère les exceptions signalant qu'un collaborateur est introuvable.
     *
     * @param exception exception contenant l'identifiant du collaborateur recherché
     * @return une réponse HTTP 404 contenant le message de l'exception
     */
    @ExceptionHandler(CollaboratorNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleCollaboratorNotFound(
            CollaboratorNotFoundException exception
    ) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(Map.of("message", exception.getMessage()));
    }
}