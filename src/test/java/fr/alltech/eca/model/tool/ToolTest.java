package fr.alltech.eca.model.tool;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ToolTest {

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
    void shouldAcceptValidTool() {
        Tool tool = new Tool(
                "TEAMS",
                "Microsoft Teams",
                "Communication and collaboration platform",
                "https://teams.microsoft.com"
        );

        assertThat(validator.validate(tool)).isEmpty();
    }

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