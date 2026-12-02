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

/**
 * Tests unitaires du modèle {@link Collaborator}.
 *
 * <p>Vérifie l'initialisation des propriétés, les valeurs par défaut,
 * les contraintes de validation et la gestion des données embarquées.</p>
 */
class CollaboratorTest {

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
     * Vérifie que le constructeur initialise correctement les informations
     * d'identité fournies.
     */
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

    /**
     * Vérifie les valeurs initiales d'un collaborateur créé sans paramètre.
     *
     * <p>L'onboarding doit être incomplet et les listes de tags, de préférences
     * d'outils et d'outils personnels doivent être initialisées et vides.</p>
     */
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

    /**
     * Vérifie qu'un collaborateur dont les informations obligatoires sont valides
     * ne présente aucune violation de contrainte.
     */
    @Test
    void shouldAcceptValidCollaborator() {
        Collaborator collaborator = createValidCollaborator();

        Set<?> violations = validator.validate(collaborator);

        assertTrue(violations.isEmpty());
    }

    /**
     * Vérifie qu'un collaborateur sans aucune information obligatoire est rejeté.
     *
     * <p>Le nombre de violations attendu correspond aux cinq champs obligatoires.</p>
     */
    @Test
    void shouldRejectCollaboratorWithMissingRequiredFields() {
        Collaborator collaborator = new Collaborator();

        Set<?> violations = validator.validate(collaborator);

        assertEquals(5, violations.size());
    }

    /**
     * Vérifie que les champs obligatoires contenant uniquement des espaces sont rejetés.
     *
     * <p>Les violations doivent concerner l'identifiant AD, le prénom, le nom
     * et le code de l'agence.</p>
     */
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

    /**
     * Vérifie qu'une adresse e-mail ne respectant pas le format attendu est rejetée.
     *
     * <p>La violation doit concerner le champ {@code email}.</p>
     */
    @Test
    void shouldRejectCollaboratorWithInvalidEmail() {
        Collaborator collaborator = createValidCollaborator();
        collaborator.setEmail("invalid-email");

        Set<ConstraintViolation<Collaborator>> violations = validator.validate(collaborator);

        assertTrue(violations.stream().anyMatch(
                violation -> violation.getPropertyPath().toString().equals("email")
        ));
    }

    /**
     * Vérifie que les champs facultatifs du profil peuvent être laissés à null.
     *
     * <p>L'absence de présentation et de photo ne doit pas invalider le collaborateur.</p>
     */
    @Test
    void shouldAllowOptionalProfileFieldsToBeNull() {
        Collaborator collaborator = createValidCollaborator();
        collaborator.setPresentation(null);
        collaborator.setPhotoUrl(null);

        Set<ConstraintViolation<Collaborator>> violations = validator.validate(collaborator);

        assertTrue(violations.isEmpty());
    }

    /**
     * Vérifie que les setters remplacent les listes nulles par des listes vides.
     *
     * <p>Les propriétés concernées sont les tags, les préférences d'outils
     * et les outils personnels.</p>
     */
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

    /**
     * Vérifie que les contraintes de validation des objets embarqués sont appliquées.
     *
     * <p>Un tag dont le type est vide doit notamment produire une violation
     * sur {@code tags[0].type}.</p>
     */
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

    /**
     * Crée un collaborateur avec les informations obligatoires valides,
     * utilisé comme base pour les tests de validation.
     *
     * @return un collaborateur valide
     */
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