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
 * Tests unitaires du modèle {@link Tag}.
 *
 * <p>Vérifie l'initialisation des propriétés, les contraintes de validation
 * et la mise à jour des valeurs d'un tag.</p>
 */
class TagTest {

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
     * Vérifie que le constructeur initialise correctement le type et la valeur du tag.
     */
    @Test
    void shouldCreateTagWithProvidedValues() {
        Tag tag = new Tag("competence", "Java");

        assertEquals("competence", tag.getType());
        assertEquals("Java", tag.getValue());
    }

    /**
     * Vérifie les valeurs initiales d'un tag créé sans paramètre.
     *
     * <p>Le type et la valeur ne sont pas initialisés par le constructeur par défaut.</p>
     */
    @Test
    void shouldCreateTagWithDefaultConstructor() {
        Tag tag = new Tag();

        assertNull(tag.getType());
        assertNull(tag.getValue());
    }

    /**
     * Vérifie qu'un tag dont le type et la valeur sont renseignés est valide.
     *
     * <p>Aucune violation de contrainte ne doit être retournée.</p>
     */
    @Test
    void shouldAcceptValidTag() {
        Tag tag = new Tag("competence", "Java");

        Set<ConstraintViolation<Tag>> violations =
                validator.validate(tag);

        assertTrue(violations.isEmpty());
    }

    /**
     * Vérifie qu'un tag dont le type ne contient que des espaces est rejeté.
     *
     * <p>La violation doit concerner le champ {@code type}.</p>
     */
    @Test
    void shouldRejectTagWithBlankType() {
        Tag tag = new Tag(" ", "Java");

        Set<ConstraintViolation<Tag>> violations =
                validator.validate(tag);

        assertTrue(violations.stream().anyMatch(
                violation -> violation.getPropertyPath().toString().equals("type")
        ));
    }

    /**
     * Vérifie qu'un tag dont la valeur ne contient que des espaces est rejeté.
     *
     * <p>La violation doit concerner le champ {@code value}.</p>
     */
    @Test
    void shouldRejectTagWithBlankValue() {
        Tag tag = new Tag("competence", " ");

        Set<ConstraintViolation<Tag>> violations =
                validator.validate(tag);

        assertTrue(violations.stream().anyMatch(
                violation -> violation.getPropertyPath().toString().equals("value")
        ));
    }

    /**
     * Vérifie qu'un tag dont le type et la valeur sont absents est rejeté
     * pour ces deux propriétés.
     */
    @Test
    void shouldRejectTagWithMissingTypeAndValue() {
        Tag tag = new Tag();

        Set<ConstraintViolation<Tag>> violations =
                validator.validate(tag);

        assertEquals(2, violations.size());
    }

    /**
     * Vérifie que le type et la valeur d'un tag peuvent être modifiés à l'aide des setters.
     */
    @Test
    void shouldUpdateTagValuesThroughSetters() {
        Tag tag = new Tag();

        tag.setType("client");
        tag.setValue("Massif");

        assertEquals("client", tag.getType());
        assertEquals("Massif", tag.getValue());
    }
}