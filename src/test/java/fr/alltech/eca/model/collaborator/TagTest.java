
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

class TagTest {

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
    void shouldCreateTagWithProvidedValues() {
        Tag tag = new Tag("competence", "Java");

        assertEquals("competence", tag.getType());
        assertEquals("Java", tag.getValue());
    }

    @Test
    void shouldCreateTagWithDefaultConstructor() {
        Tag tag = new Tag();

        assertNull(tag.getType());
        assertNull(tag.getValue());
    }

    @Test
    void shouldAcceptValidTag() {
        Tag tag = new Tag("competence", "Java");

        Set<ConstraintViolation<Tag>> violations =
                validator.validate(tag);

        assertTrue(violations.isEmpty());
    }

    @Test
    void shouldRejectTagWithBlankType() {
        Tag tag = new Tag(" ", "Java");

        Set<ConstraintViolation<Tag>> violations =
                validator.validate(tag);

        assertTrue(violations.stream().anyMatch(
                violation -> violation.getPropertyPath().toString().equals("type")
        ));
    }

    @Test
    void shouldRejectTagWithBlankValue() {
        Tag tag = new Tag("competence", " ");

        Set<ConstraintViolation<Tag>> violations =
                validator.validate(tag);

        assertTrue(violations.stream().anyMatch(
                violation -> violation.getPropertyPath().toString().equals("value")
        ));
    }

    @Test
    void shouldRejectTagWithMissingTypeAndValue() {
        Tag tag = new Tag();

        Set<ConstraintViolation<Tag>> violations =
                validator.validate(tag);

        assertEquals(2, violations.size());
    }

    @Test
    void shouldUpdateTagValuesThroughSetters() {
        Tag tag = new Tag();

        tag.setType("client");
        tag.setValue("Massif");

        assertEquals("client", tag.getType());
        assertEquals("Massif", tag.getValue());
    }
}
