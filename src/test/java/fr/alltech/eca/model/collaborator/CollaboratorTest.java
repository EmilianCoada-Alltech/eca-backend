
package fr.alltech.eca.model.collaborator;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class CollaboratorTest {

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
    void shouldCreateCollaboratorWithProvidedIdentity() {
        Collaborator collaborator = new Collaborator(
                "AD-123456",
                "Jean",
                "Dupont",
                "jean.dupont@alltech.fr",
                "NIORT"
        );

        assertEquals("AD-123456", collaborator.getAdIdentifier());
        assertEquals("Jean", collaborator.getFirstName());
        assertEquals("Dupont", collaborator.getLastName());
        assertEquals("jean.dupont@alltech.fr", collaborator.getEmail());
        assertEquals("NIORT", collaborator.getAgencyCode());
    }

    @Test
    void shouldHaveDefaultValues() {
        Collaborator collaborator = new Collaborator();

        assertFalse(collaborator.isOnboardingCompleted());
        assertNotNull(collaborator.getTags());
        assertTrue(collaborator.getTags().isEmpty());

        assertNotNull(collaborator.getToolPreferences());
        assertTrue(collaborator.getToolPreferences().isEmpty());

        assertNotNull(collaborator.getPersonalTools());
        assertTrue(collaborator.getPersonalTools().isEmpty());
    }

    @Test
    void shouldAcceptValidCollaborator() {
        Collaborator collaborator = createValidCollaborator();

        Set<?> violations = validator.validate(collaborator);

        assertTrue(violations.isEmpty());
    }

    @Test
    void shouldRejectCollaboratorWithMissingRequiredFields() {
        Collaborator collaborator = new Collaborator();

        Set<?> violations = validator.validate(collaborator);

        assertEquals(5, violations.size());
    }

    @Test
    void shouldRejectCollaboratorWithBlankRequiredFields() {
        Collaborator collaborator = new Collaborator(
                " ",
                " ",
                " ",
                "jean.dupont@alltech.fr",
                " "
        );

        Set<ConstraintViolation<Collaborator>> violations = validator.validate(collaborator);

        assertTrue(violations.stream().anyMatch(
                violation -> violation.getPropertyPath().toString().equals("adIdentifier")
        ));
        assertTrue(violations.stream().anyMatch(
                violation -> violation.getPropertyPath().toString().equals("firstName")
        ));
        assertTrue(violations.stream().anyMatch(
                violation -> violation.getPropertyPath().toString().equals("lastName")
        ));
        assertTrue(violations.stream().anyMatch(
                violation -> violation.getPropertyPath().toString().equals("agencyCode")
        ));
    }

    @Test
    void shouldRejectCollaboratorWithInvalidEmail() {
        Collaborator collaborator = createValidCollaborator();
        collaborator.setEmail("invalid-email");

        Set<ConstraintViolation<Collaborator>> violations = validator.validate(collaborator);

        assertTrue(violations.stream().anyMatch(
                violation -> violation.getPropertyPath().toString().equals("email")
        ));
    }

    @Test
    void shouldAllowOptionalProfileFieldsToBeNull() {
        Collaborator collaborator = createValidCollaborator();
        collaborator.setPresentation(null);
        collaborator.setPhotoUrl(null);

        Set<ConstraintViolation<Collaborator>> violations = validator.validate(collaborator);

        assertTrue(violations.isEmpty());
    }

    @Test
    void shouldReplaceNullListsWithEmptyLists() {
        Collaborator collaborator = createValidCollaborator();

        collaborator.setTags(null);
        collaborator.setToolPreferences(null);
        collaborator.setPersonalTools(null);

        assertNotNull(collaborator.getTags());
        assertTrue(collaborator.getTags().isEmpty());

        assertNotNull(collaborator.getToolPreferences());
        assertTrue(collaborator.getToolPreferences().isEmpty());

        assertNotNull(collaborator.getPersonalTools());
        assertTrue(collaborator.getPersonalTools().isEmpty());
    }

    @Test
    void shouldValidateEmbeddedObjects() {
        Collaborator collaborator = createValidCollaborator();

        collaborator.setTags(List.of(new Tag("", "Java")));

        Set<ConstraintViolation<Collaborator>> violations = validator.validate(collaborator);

        assertTrue(violations.stream().anyMatch(
                violation -> violation.getPropertyPath().toString()
                        .equals("tags[0].type")
        ));
    }

    private Collaborator createValidCollaborator() {
        return new Collaborator(
                "AD-123456",
                "Jean",
                "Dupont",
                "jean.dupont@alltech.fr",
                "NIORT"
        );
    }
}
