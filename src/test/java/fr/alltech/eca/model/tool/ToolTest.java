package fr.alltech.eca.model.tool;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests unitaires du modèle {@link Tool}.
 *
 * <p>Vérifie les contraintes de validation des propriétés obligatoires
 * et la possibilité de laisser la description facultative à null.</p>
 */
class ToolTest {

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
     * Vérifie qu'un outil disposant de toutes les informations obligatoires
     * est accepté par le validateur.
     */
    @Test
    void shouldAcceptValidTool() {
        Tool tool = new Tool(
                "TEAMS",
                "Microsoft Teams",
                "Communication and collaboration platform",
                "https://teams.microsoft.com"
        );

        assertThat(validator.validate(tool)).isEmpty();
    }

    /**
     * Vérifie qu'un identifiant d'outil vide est rejeté.
     *
     * <p>La violation doit concerner le champ {@code id}.</p>
     */
    @Test
    void shouldRejectBlankId() {
        Tool tool = new Tool(
                " ",
                "Microsoft Teams",
                null,
                "https://teams.microsoft.com"
        );

        assertThat(validator.validate(tool))
                .extracting(violation -> violation.getPropertyPath().toString())
                .contains("id");
    }

    /**
     * Vérifie qu'un nom d'outil vide est rejeté.
     *
     * <p>La violation doit concerner le champ {@code name}.</p>
     */
    @Test
    void shouldRejectBlankName() {
        Tool tool = new Tool(
                "TEAMS",
                "",
                null,
                "https://teams.microsoft.com"
        );

        assertThat(validator.validate(tool))
                .extracting(violation -> violation.getPropertyPath().toString())
                .contains("name");
    }

    /**
     * Vérifie qu'une URL vide est rejetée.
     *
     * <p>La violation doit concerner le champ {@code url}.</p>
     */
    @Test
    void shouldRejectBlankUrl() {
        Tool tool = new Tool(
                "TEAMS",
                "Microsoft Teams",
                null,
                " "
        );

        assertThat(validator.validate(tool))
                .extracting(violation -> violation.getPropertyPath().toString())
                .contains("url");
    }

    /**
     * Vérifie qu'un outil sans description reste valide.
     *
     * <p>La description est facultative et peut être définie à null.</p>
     */
    @Test
    void shouldAcceptToolWithoutDescription() {
        Tool tool = new Tool(
                "TEAMS",
                "Microsoft Teams",
                null,
                "https://teams.microsoft.com"
        );

        assertThat(validator.validate(tool)).isEmpty();
    }
}