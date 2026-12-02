package fr.alltech.eca.repository.collaborator;

import fr.alltech.eca.model.collaborator.Collaborator;

import java.util.List;

/**
 * Définit les opérations de recherche spécifiques aux collaborateurs.
 * Les implémentations fournissent la logique de recherche adaptée aux critères de l'application.
 */
public interface CollaboratorSearchRepository {

    /**
     * Recherche des collaborateurs à partir d'un terme ou d'une expression.
     *
     * @param query terme ou expression utilisé pour effectuer la recherche
     * @return liste des collaborateurs correspondant à la recherche
     */
    List<Collaborator> search(String query);
}