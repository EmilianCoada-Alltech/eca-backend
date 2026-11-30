package fr.alltech.eca.model.agency;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AgencyAddressTest {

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
    void shouldAcceptValidAddress() {
        AgencyAddress address = new AgencyAddress(
                "7 Esp. de la République",
                "79000",
                "Niort"
        );

        assertThat(validator.validate(address)).isEmpty();
    }

    @Test
    void shouldRejectBlankStreetAddress() {
        AgencyAddress address = new AgencyAddress("", "79000", "Niort");

        assertThat(validator.validate(address))
                .extracting(violation -> violation.getPropertyPath().toString())
                .contains("streetAddress");
    }

    @Test
    void shouldRejectBlankPostalCode() {
        AgencyAddress address = new AgencyAddress(
                "7 Esp. de la République", " ", "Niort"
        );

        assertThat(validator.validate(address))
                .extracting(violation -> violation.getPropertyPath().toString())
                .contains("postalCode");
    }

    @Test
    void shouldRejectBlankCity() {
        AgencyAddress address = new AgencyAddress(
                "7 Esp. de la République", "79000", ""
        );

        assertThat(validator.validate(address))
                .extracting(violation -> violation.getPropertyPath().toString())
                .contains("city");
    }
}