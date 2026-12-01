package fr.alltech.eca.repository.collaborator;

import fr.alltech.eca.model.collaborator.Collaborator;

import java.util.List;

public interface CollaboratorSearchRepository {

    List<Collaborator> search(String query);
}