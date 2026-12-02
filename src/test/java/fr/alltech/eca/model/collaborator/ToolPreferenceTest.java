package fr.alltech.eca.model.collaborator;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires du modèle {@link ToolPreference}.
 *
 * <p>Vérifie l'initialisation des propriétés, les valeurs par défaut,
 * les contraintes de validation et la mise à jour des préférences d'un outil officiel.</p>
 */
class ToolPreferenceTest {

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
     * Vérifie que le constructeur initialise correctement l'identifiant de l'outil,
     * sa visibilité et sa position.
     */
    @Test
    void shouldCreateToolPreferenceWithProvidedValues() {
        ToolPreference preference = new ToolPreference("TEAMS", false, 2);

        assertEquals("TEAMS", preference.getToolId());
        assertFalse(preference.isVisible());
        assertEquals(2, preference.getPosition());
    }

    /**
     * Vérifie les valeurs par défaut d'une préférence créée sans paramètre.
     *
     * <p>L'identifiant n'est pas initialisé, la visibilité est activée par défaut
     * et la position commence à zéro.</p>
     */
    @Test
    void shouldHaveDefaultValues() {
        ToolPreference preference = new ToolPreference();

        assertNull(preference.getToolId());
        assertTrue(preference.isVisible());
        assertEquals(0, preference.getPosition());
    }

    /**
     * Vérifie qu'une préférence dont l'identifiant est renseigné et la position
     * valide ne présente aucune violation de contrainte.
     */
    @Test
    void shouldAcceptValidToolPreference() {
        ToolPreference preference = new ToolPreference("TEAMS", true, 0);

        Set<ConstraintViolation<ToolPreference>> violations =
                validator.validate(preference);

        assertTrue(violations.isEmpty());
    }

    /**
     * Vérifie qu'une préférence dont l'identifiant ne contient que des espaces est rejetée.
     *
     * <p>La violation doit concerner le champ {@code toolId}.</p>
     */
    @Test
    void shouldRejectToolPreferenceWithBlankToolId() {
        ToolPreference preference = new ToolPreference(" ", true, 0);

        Set<ConstraintViolation<ToolPreference>> violations =
                validator.validate(preference);

        assertTrue(violations.stream().anyMatch(
                violation -> violation.getPropertyPath().toString().equals("toolId")
        ));
    }

    /**
     * Vérifie qu'une position négative est rejetée.
     *
     * <p>La violation doit concerner le champ {@code position}.</p>
     */
    @Test
    void shouldRejectToolPreferenceWithNegativePosition() {
        ToolPreference preference = new ToolPreference("TEAMS", true, -1);

        Set<ConstraintViolation<ToolPreference>> violations =
                validator.validate(preference);

        assertTrue(violations.stream().anyMatch(
                violation -> violation.getPropertyPath().toString().equals("position")
        ));
    }

    /**
     * Vérifie que l'identifiant de l'outil, sa visibilité et sa position
     * peuvent être modifiés à l'aide des setters.
     */
    @Test
    void shouldUpdateValuesThroughSetters() {
        ToolPreference preference = new ToolPreference();

        preference.setToolId("MOOCIT");
        preference.setVisible(false);
        preference.setPosition(3);

        assertEquals("MOOCIT", preference.getToolId());
        assertFalse(preference.isVisible());
        assertEquals(3, preference.getPosition());
    }
}