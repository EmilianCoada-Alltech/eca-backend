
package fr.alltech.eca.model.notification;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class NotificationTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        validatorFactory.close();
    }

    @Test
    void shouldAcceptValidNotification() {
        Notification notification = new Notification(
                "NOTIF-001",
                "COLLAB-001",
                "MISSION",
                "A new mission has been assigned to you."
        );

        assertTrue(validator.validate(notification).isEmpty());
    }

    @Test
    void shouldRejectBlankId() {
        Notification notification = new Notification(
                " ",
                "COLLAB-001",
                "MISSION",
                "A new mission has been assigned to you."
        );

        assertFalse(validator.validate(notification).isEmpty());
    }

    @Test
    void shouldRejectBlankCollaboratorId() {
        Notification notification = new Notification(
                "NOTIF-001",
                " ",
                "MISSION",
                "A new mission has been assigned to you."
        );

        assertFalse(validator.validate(notification).isEmpty());
    }

    @Test
    void shouldRejectBlankType() {
        Notification notification = new Notification(
                "NOTIF-001",
                "COLLAB-001",
                " ",
                "A new mission has been assigned to you."
        );

        assertFalse(validator.validate(notification).isEmpty());
    }

    @Test
    void shouldRejectBlankMessage() {
        Notification notification = new Notification(
                "NOTIF-001",
                "COLLAB-001",
                "MISSION",
                " "
        );

        assertFalse(validator.validate(notification).isEmpty());
    }

    @Test
    void shouldRejectNullCreatedAt() {
        Notification notification = new Notification(
                "NOTIF-001",
                "COLLAB-001",
                "MISSION",
                "A new mission has been assigned to you."
        );
        notification.setCreatedAt(null);

        assertFalse(validator.validate(notification).isEmpty());
    }

    @Test
    void shouldDefaultToUnread() {
        Notification notification = new Notification(
                "NOTIF-001",
                "COLLAB-001",
                "MISSION",
                "A new mission has been assigned to you."
        );

        assertFalse(notification.isRead());
    }

    @Test
    void shouldAssignCreationTimestampAutomatically() {
        Instant beforeCreation = Instant.now();

        Notification notification = new Notification(
                "NOTIF-001",
                "COLLAB-001",
                "MISSION",
                "A new mission has been assigned to you."
        );

        Instant afterCreation = Instant.now();

        assertNotNull(notification.getCreatedAt());
        assertFalse(notification.getCreatedAt().isBefore(beforeCreation));
        assertFalse(notification.getCreatedAt().isAfter(afterCreation));
    }
}
