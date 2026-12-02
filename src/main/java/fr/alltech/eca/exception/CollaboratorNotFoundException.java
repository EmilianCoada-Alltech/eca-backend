package fr.alltech.eca.exception;

/**
 * Exception levée lorsqu'un collaborateur ne peut pas être retrouvé
 * à partir de son identifiant AD.
 */
public class CollaboratorNotFoundException extends RuntimeException {

    /**
     * Crée une exception indiquant que le collaborateur recherché est introuvable.
     *
     * @param adIdentifier identifiant AD du collaborateur recherché
     */
    public CollaboratorNotFoundException(String adIdentifier) {
        super("Collaborator not found: " + adIdentifier);
    }
}