
package fr.alltech.eca.repository.notification;

import fr.alltech.eca.model.notification.Notification;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.mongodb.test.autoconfigure.DataMongoTest;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for the Notification repository.
 * Verifies notification persistence and standard CRUD operations.
 */
@DataMongoTest
class NotificationRepositoryTest {

    @Autowired
    private NotificationRepository notificationRepository;

    /**
     * Removes test data after each test to avoid interference
     * between test executions.
     */
    @AfterEach
    void cleanUp() {
        notificationRepository.deleteAll();
    }

    /**
     * Verifies that a notification can be saved and retrieved
     * with all its information intact.
     */
    @Test
    void shouldSaveAndRetrieveNotification() {
        // Preparation
        Notification notification = new Notification(
                "NOTIF-001",
                "COLLAB-001",
                "PROFILE_UPDATE",
                "Your profile has been updated."
        );

        // Execution
        Notification savedNotification =
                notificationRepository.save(notification);

        // Verification
        assertThat(savedNotification.getId()).isEqualTo("NOTIF-001");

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
     * Verifies that multiple notifications can be stored
     * and retrieved from the collection.
     */
    @Test
    void shouldSaveAndRetrieveMultipleNotifications() {
        // Preparation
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

        // Execution
        notificationRepository.save(firstNotification);
        notificationRepository.save(secondNotification);

        // Verification
        assertThat(notificationRepository.findAll())
                .hasSize(2);
    }

    /**
     * Verifies that a notification can be updated.
     */
    @Test
    void shouldUpdateNotification() {
        // Preparation
        Notification notification = new Notification(
                "NOTIF-001",
                "COLLAB-001",
                "PROFILE_UPDATE",
                "Your profile has been updated."
        );

        notificationRepository.save(notification);

        // Execution
        notification.setRead(true);
        notificationRepository.save(notification);

        // Verification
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
     * Verifies that a notification can be deleted by its identifier.
     */
    @Test
    void shouldDeleteNotificationById() {
        // Preparation
        Notification notification = new Notification(
                "NOTIF-001",
                "COLLAB-001",
                "PROFILE_UPDATE",
                "Your profile has been updated."
        );

        notificationRepository.save(notification);

        // Execution
        notificationRepository.deleteById("NOTIF-001");

        // Verification
        assertThat(notificationRepository.findById("NOTIF-001"))
                .isEmpty();
    }

    /**
     * Verifies that the repository can determine whether
     * a notification exists.
     */
    @Test
    void shouldCheckIfNotificationExists() {
        // Preparation
        Notification notification = new Notification(
                "NOTIF-001",
                "COLLAB-001",
                "PROFILE_UPDATE",
                "Your profile has been updated."
        );

        notificationRepository.save(notification);

        // Verification
        assertThat(notificationRepository.existsById("NOTIF-001"))
                .isTrue();

        assertThat(notificationRepository.existsById("NOTIF-999"))
                .isFalse();
    }
}
