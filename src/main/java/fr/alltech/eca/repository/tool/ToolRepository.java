package fr.alltech.eca.repository.tool;

import fr.alltech.eca.model.tool.Tool;
import org.springframework.data.mongodb.repository.MongoRepository;

/**
 * Fournit les opérations d'accès aux données des outils.
 * Hérite des opérations CRUD standard de Spring Data MongoDB.
 */
public interface ToolRepository extends MongoRepository<Tool, String> {
}