package fr.alltech.eca.model.notification;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires du modèle {@link Notification}.
 *
 * <p>Vérifie les contraintes de validation, les valeurs par défaut et
 * l'initialisation automatique de la date de création d'une notification.</p>
 */
class NotificationTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    /**
     * Initialise le moteur de validation avant l'exécution des tests.
     *
     * <p>Le validateur est partagé par l'ensemble des tests de cette classe.</p>
     */
    @BeforeAll
    static void setUp() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    /**
     * Ferme la fabrique de validateurs après l'exécution de tous les tests.
     */
    @AfterAll
    static void tearDown() {
        validatorFactory.close();
    }

    /**
     * Vérifie qu'une notification disposant de toutes les informations obligatoires
     * est acceptée par le validateur.
     */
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

    /**
     * Vérifie qu'un identifiant de notification vide est rejeté.
     */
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

    /**
     * Vérifie qu'une notification sans identifiant de collaborateur est rejetée.
     */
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

    /**
     * Vérifie qu'une notification dont le type est vide est rejetée.
     */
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

    /**
     * Vérifie qu'une notification dont le message est vide est rejetée.
     */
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

    /**
     * Vérifie que la date de création est obligatoire.
     *
     * <p>Une notification dont la propriété {@code createdAt} est explicitement
     * définie à null doit être rejetée.</p>
     */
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

    /**
     * Vérifie qu'une notification est marquée comme non lue par défaut.
     */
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

    /**
     * Vérifie que la date de création est attribuée automatiquement lors
     * de l'instanciation d'une notification.
     *
     * <p>La date générée doit être comprise entre les instants relevés
     * immédiatement avant et après la création de l'objet.</p>
     */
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