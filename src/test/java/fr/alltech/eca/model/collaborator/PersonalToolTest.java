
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

class PersonalToolTest {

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
    void shouldCreatePersonalToolWithProvidedValues() {
        PersonalTool tool = new PersonalTool(
                "My Dashboard",
                "Personal project tracking",
                "https://example.com"
        );

        assertEquals("My Dashboard", tool.getName());
        assertEquals("Personal project tracking", tool.getDescription());
        assertEquals("https://example.com", tool.getUrl());
    }

    @Test
    void shouldCreatePersonalToolWithDefaultConstructor() {
        PersonalTool tool = new PersonalTool();

        assertNull(tool.getName());
        assertNull(tool.getDescription());
        assertNull(tool.getUrl());
    }

    @Test
    void shouldAcceptValidPersonalTool() {
        PersonalTool tool = new PersonalTool(
                "My Dashboard",
                "Personal project tracking",
                "https://example.com"
        );

        Set<ConstraintViolation<PersonalTool>> violations =
                validator.validate(tool);

        assertTrue(violations.isEmpty());
    }

    @Test
    void shouldRejectPersonalToolWithBlankName() {
        PersonalTool tool = new PersonalTool(
                " ",
                "Personal project tracking",
                "https://example.com"
        );

        Set<ConstraintViolation<PersonalTool>> violations =
                validator.validate(tool);

        assertTrue(violations.stream().anyMatch(
                violation -> violation.getPropertyPath().toString().equals("name")
        ));
    }

    @Test
    void shouldRejectPersonalToolWithBlankUrl() {
        PersonalTool tool = new PersonalTool(
                "My Dashboard",
                "Personal project tracking",
                " "
        );

        Set<ConstraintViolation<PersonalTool>> violations =
                validator.validate(tool);

        assertTrue(violations.stream().anyMatch(
                violation -> violation.getPropertyPath().toString().equals("url")
        ));
    }

    @Test
    void shouldRejectPersonalToolWithMissingNameAndUrl() {
        PersonalTool tool = new PersonalTool();

        Set<ConstraintViolation<PersonalTool>> violations =
                validator.validate(tool);

        assertEquals(2, violations.size());
    }

    @Test
    void shouldAllowNullDescription() {
        PersonalTool tool = new PersonalTool(
                "My Dashboard",
                null,
                "https://example.com"
        );

        Set<ConstraintViolation<PersonalTool>> violations =
                validator.validate(tool);

        assertTrue(violations.isEmpty());
    }

    @Test
    void shouldUpdateValuesThroughSetters() {
        PersonalTool tool = new PersonalTool();

        tool.setName("My Dashboard");
        tool.setDescription("Project tracking");
        tool.setUrl("https://example.com");

        assertEquals("My Dashboard", tool.getName());
        assertEquals("Project tracking", tool.getDescription());
        assertEquals("https://example.com", tool.getUrl());
    }
}
