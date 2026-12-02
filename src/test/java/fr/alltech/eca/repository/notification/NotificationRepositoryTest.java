package fr.alltech.eca.repository.notification;

import fr.alltech.eca.model.notification.Notification;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.mongodb.test.autoconfigure.DataMongoTest;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests d'intégration du repository {@link NotificationRepository}.
 * Vérifie la persistance des notifications et les opérations CRUD
 * standard dans MongoDB.
 */
@DataMongoTest
class NotificationRepositoryTest {

    @Autowired
    private NotificationRepository notificationRepository;

    /**
     * Supprime les données de la collection après chaque test
     * afin d'éviter toute interférence entre les exécutions.
     */
    @AfterEach
    void cleanUp() {
        notificationRepository.deleteAll();
    }

    /**
     * Vérifie qu'une notification peut être enregistrée puis récupérée
     * avec toutes ses informations intactes.
     */
    @Test
    void shouldSaveAndRetrieveNotification() {
        // Préparation : crée une notification destinée à un collaborateur.
        Notification notification = new Notification(
                "NOTIF-001",
                "COLLAB-001",
                "PROFILE_UPDATE",
                "Your profile has been updated."
        );

        // Exécution : enregistre la notification dans MongoDB.
        Notification savedNotification =
                notificationRepository.save(notification);

        // Vérification : contrôle l'identifiant attribué à la notification.
        assertThat(savedNotification.getId()).isEqualTo("NOTIF-001");

        // Récupération et vérification des informations persistées.
        assertThat(notificationRepository.findById("NOTIF-001"))
                .isPresent()
                .get()
                .satisfies(found -> {
                    assertThat(found.getCollaboratorId())
                            .isEqualTo("COLLAB-001");
                    assertThat(found.getType())
                            .isEqualTo("PROFILE_UPDATE");
                    assertThat(found.getMessage())
                            .isEqualTo("Your profile has been updated.");
                    assertThat(found.isRead()).isFalse();
                    assertThat(found.getCreatedAt()).isNotNull();
                });
    }

    /**
     * Vérifie que plusieurs notifications peuvent être enregistrées
     * et retrouvées dans la collection.
     */
    @Test
    void shouldSaveAndRetrieveMultipleNotifications() {
        // Préparation : crée deux notifications destinées à des collaborateurs différents.
        Notification firstNotification = new Notification(
                "NOTIF-001",
                "COLLAB-001",
                "PROFILE_UPDATE",
                "Your profile has been updated."
        );

        Notification secondNotification = new Notification(
                "NOTIF-002",
                "COLLAB-002",
                "NEW_MESSAGE",
                "You have received a new message."
        );

        // Exécution : enregistre les deux notifications.
        notificationRepository.save(firstNotification);
        notificationRepository.save(secondNotification);

        // Vérification : les deux documents sont présents dans la collection.
        assertThat(notificationRepository.findAll())
                .hasSize(2);
    }

    /**
     * Vérifie qu'une notification peut être mise à jour et que
     * les modifications sont correctement persistées dans MongoDB.
     */
    @Test
    void shouldUpdateNotification() {
        // Préparation : crée et enregistre une notification non lue.
        Notification notification = new Notification(
                "NOTIF-001",
                "COLLAB-001",
                "PROFILE_UPDATE",
                "Your profile has been updated."
        );

        notificationRepository.save(notification);

        // Exécution : marque la notification comme lue puis enregistre la modification.
        notification.setRead(true);
        notificationRepository.save(notification);

        // Vérification : contrôle le nouvel état et la conservation du message.
        assertThat(notificationRepository.findById("NOTIF-001"))
                .isPresent()
                .get()
                .satisfies(found -> {
                    assertThat(found.isRead()).isTrue();
                    assertThat(found.getMessage())
                            .isEqualTo("Your profile has been updated.");
                });
    }

    /**
     * Vérifie qu'une notification peut être supprimée à partir
     * de son identifiant et qu'elle n'est ensuite plus accessible.
     */
    @Test
    void shouldDeleteNotificationById() {
        // Préparation : crée et enregistre une notification.
        Notification notification = new Notification(
                "NOTIF-001",
                "COLLAB-001",
                "PROFILE_UPDATE",
                "Your profile has been updated."
        );

        notificationRepository.save(notification);

        // Exécution : supprime la notification à partir de son identifiant.
        notificationRepository.deleteById("NOTIF-001");

        // Vérification : confirme que la notification n'existe plus.
        assertThat(notificationRepository.findById("NOTIF-001"))
                .isEmpty();
    }

    /**
     * Vérifie que le repository permet de déterminer si une notification
     * existe ou non à partir de son identifiant.
     */
    @Test
    void shouldCheckIfNotificationExists() {
        // Préparation : crée et enregistre une notification.
        Notification notification = new Notification(
                "NOTIF-001",
                "COLLAB-001",
                "PROFILE_UPDATE",
                "Your profile has been updated."
        );

        notificationRepository.save(notification);

        // Vérification : distingue un identifiant existant d'un identifiant absent.
        assertThat(notificationRepository.existsById("NOTIF-001"))
                .isTrue();

        assertThat(notificationRepository.existsById("NOTIF-999"))
                .isFalse();
    }
}