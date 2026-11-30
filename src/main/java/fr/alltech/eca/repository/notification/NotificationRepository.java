
package fr.alltech.eca.repository.notification;

import fr.alltech.eca.model.notification.Notification;
import org.springframework.data.mongodb.repository.MongoRepository;

/**
 * Fournit les opérations d'accès aux données des notifications.
 */
public interface NotificationRepository
        extends MongoRepository<Notification, String> {
}
