package fr.alltech.eca.repository.agency;

import fr.alltech.eca.model.agency.Agency;
import org.springframework.data.mongodb.repository.MongoRepository;

/**
 * Fournit les opérations d'accès aux données des agences.
 * Hérite des opérations CRUD standard de Spring Data MongoDB.
 */
public interface AgencyRepository extends MongoRepository<Agency, String> {
}