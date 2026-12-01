package fr.alltech.eca.repository.collaborator;

import fr.alltech.eca.model.collaborator.Collaborator;
import org.springframework.data.mongodb.repository.MongoRepository;

/**
 * Fournit les opérations d'accès aux données des collaborateurs.
 */
public interface CollaboratorRepository extends MongoRepository<Collaborator, String>, CollaboratorSearchRepository {


}
