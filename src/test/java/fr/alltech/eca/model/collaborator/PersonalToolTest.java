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
 * Tests unitaires du modèle {@link PersonalTool}.
 *
 * <p>Vérifie l'initialisation des propriétés, les valeurs par défaut,
 * les contraintes de validation et la mise à jour des informations d'un outil personnel.</p>
 */
class PersonalToolTest {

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
     * Vérifie que le constructeur initialise correctement les propriétés fournies.
     */
    @Test
    void shouldCreatePersonalToolWithProvidedValues() {
        PersonalTool tool = new PersonalTool(
                "2",
                "My Dashboard",
                "Personal project tracking",
                "https://example.com",
                false,
                2
        );

        assertEquals("My Dashboard", tool.getName());
        assertEquals("Personal project tracking", tool.getDescription());
        assertEquals("https://example.com", tool.getUrl());
        assertFalse(tool.isVisible());
        assertEquals(2, tool.getPosition());
    }

    /**
     * Vérifie les valeurs par défaut d'un outil personnel créé sans paramètre.
     *
     * <p>Les propriétés textuelles ne sont pas initialisées, la visibilité est activée
     * par défaut et la position commence à zéro.</p>
     */
    @Test
    void shouldCreatePersonalToolWithDefaultConstructor() {
        PersonalTool tool = new PersonalTool();

        assertNull(tool.getName());
        assertNull(tool.getDescription());
        assertNull(tool.getUrl());
        assertTrue(tool.isVisible());
        assertEquals(0, tool.getPosition());
    }

    /**
     * Vérifie qu'un outil personnel disposant de toutes les informations obligatoires
     * valides ne présente aucune violation de contrainte.
     */
    @Test
    void shouldAcceptValidPersonalTool() {
        PersonalTool tool = new PersonalTool(
                "1",
                "My Dashboard",
                "Personal project tracking",
                "https://example.com",
                true,
                1
        );

        Set<ConstraintViolation<PersonalTool>> violations =
                validator.validate(tool);

        assertTrue(violations.isEmpty());
    }

    /**
     * Vérifie qu'un outil personnel dont le nom ne contient que des espaces est rejeté.
     *
     * <p>La violation doit concerner le champ {@code name}.</p>
     */
    @Test
    void shouldRejectPersonalToolWithBlankName() {
        PersonalTool tool = new PersonalTool(
                "1",
                " ",
                "Personal project tracking",
                "https://example.com",
                true,
                1
        );

        Set<ConstraintViolation<PersonalTool>> violations =
                validator.validate(tool);

        assertTrue(violations.stream().anyMatch(
                violation -> violation.getPropertyPath().toString().equals("name")
        ));
    }

    /**
     * Vérifie qu'un outil personnel dont l'URL ne contient que des espaces est rejeté.
     *
     * <p>La violation doit concerner le champ {@code url}.</p>
     */
    @Test
    void shouldRejectPersonalToolWithBlankUrl() {
        PersonalTool tool = new PersonalTool(
                "1",
                "My Dashboard",
                "Personal project tracking",
                " ",
                true,
                1
        );

        Set<ConstraintViolation<PersonalTool>> violations =
                validator.validate(tool);

        assertTrue(violations.stream().anyMatch(
                violation -> violation.getPropertyPath().toString().equals("url")
        ));
    }

    /**
     * Vérifie qu'une position négative est rejetée.
     *
     * <p>La violation doit concerner le champ {@code position}.</p>
     */
    @Test
    void shouldRejectPersonalToolWithNegativePosition() {
        PersonalTool tool = new PersonalTool(
                "1",
                "My Dashboard",
                "Personal project tracking",
                "https://example.com",
                true,
                -1
        );

        Set<ConstraintViolation<PersonalTool>> violations =
                validator.validate(tool);

        assertTrue(violations.stream().anyMatch(
                violation -> violation.getPropertyPath().toString().equals("position")
        ));
    }

    /**
     * Vérifie qu'un outil personnel sans nom ni URL est rejeté pour ces deux champs.
     */
    @Test
    void shouldRejectPersonalToolWithMissingNameAndUrl() {
        PersonalTool tool = new PersonalTool();

        Set<ConstraintViolation<PersonalTool>> violations =
                validator.validate(tool);

        assertEquals(2, violations.size());
    }

    /**
     * Vérifie que la description est facultative et peut être laissée à null.
     *
     * <p>L'absence de description ne doit pas invalider un outil dont les autres
     * propriétés obligatoires sont valides.</p>
     */
    @Test
    void shouldAllowNullDescription() {
        PersonalTool tool = new PersonalTool(
                "1",
                "My Dashboard",
                null,
                "https://example.com",
                true,
                1
        );

        Set<ConstraintViolation<PersonalTool>> violations =
                validator.validate(tool);

        assertTrue(violations.isEmpty());
    }

    /**
     * Vérifie que les propriétés de l'outil personnel peuvent être mises à jour
     * à l'aide des setters.
     */
    @Test
    void shouldUpdateValuesThroughSetters() {
        PersonalTool tool = new PersonalTool();

        tool.setName("My Dashboard");
        tool.setDescription("Project tracking");
        tool.setUrl("https://example.com");
        tool.setVisible(false);
        tool.setPosition(3);

        assertEquals("My Dashboard", tool.getName());
        assertEquals("Project tracking", tool.getDescription());
        assertEquals("https://example.com", tool.getUrl());
        assertFalse(tool.isVisible());
        assertEquals(3, tool.getPosition());
    }

    /**
     * Vérifie que la position zéro est acceptée.
     *
     * <p>La contrainte autorise donc une position égale à zéro, mais pas une
     * position négative.</p>
     */
    @Test
    void shouldAllowPositionZero() {
        PersonalTool tool = new PersonalTool(
                "1",
                "My Dashboard",
                null,
                "https://example.com",
                true,
                0
        );

        Set<ConstraintViolation<PersonalTool>> violations =
                validator.validate(tool);

        assertTrue(violations.isEmpty());
    }
}