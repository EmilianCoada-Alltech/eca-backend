package fr.alltech.eca.exception;

public class CollaboratorNotFoundException extends RuntimeException {

    public CollaboratorNotFoundException(String adIdentifier) {
        super("Collaborator not found: " + adIdentifier);
    }
}