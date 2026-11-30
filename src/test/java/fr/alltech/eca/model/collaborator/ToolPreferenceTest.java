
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

class ToolPreferenceTest {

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
    void shouldCreateToolPreferenceWithProvidedValues() {
        ToolPreference preference = new ToolPreference("TEAMS", false, 2);

        assertEquals("TEAMS", preference.getToolId());
        assertFalse(preference.isVisible());
        assertEquals(2, preference.getPosition());
    }

    @Test
    void shouldHaveDefaultValues() {
        ToolPreference preference = new ToolPreference();

        assertNull(preference.getToolId());
        assertTrue(preference.isVisible());
        assertEquals(0, preference.getPosition());
    }

    @Test
    void shouldAcceptValidToolPreference() {
        ToolPreference preference = new ToolPreference("TEAMS", true, 0);

        Set<ConstraintViolation<ToolPreference>> violations =
                validator.validate(preference);

        assertTrue(violations.isEmpty());
    }

    @Test
    void shouldRejectToolPreferenceWithBlankToolId() {
        ToolPreference preference = new ToolPreference(" ", true, 0);

        Set<ConstraintViolation<ToolPreference>> violations =
                validator.validate(preference);

        assertTrue(violations.stream().anyMatch(
                violation -> violation.getPropertyPath().toString().equals("toolId")
        ));
    }

    @Test
    void shouldRejectToolPreferenceWithNegativePosition() {
        ToolPreference preference = new ToolPreference("TEAMS", true, -1);

        Set<ConstraintViolation<ToolPreference>> violations =
                validator.validate(preference);

        assertTrue(violations.stream().anyMatch(
                violation -> violation.getPropertyPath().toString().equals("position")
        ));
    }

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
