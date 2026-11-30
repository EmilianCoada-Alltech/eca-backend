package fr.alltech.eca.model.agency;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AgencyTest {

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
    void shouldAcceptValidAgency() {
        Agency agency = new Agency(
                "NIORT",
                "Agence de Niort",
                new AgencyAddress("7 Esp. de la République", "79000", "Niort"),
                new GeoLocation(46.3237, -0.4648)
        );

        assertThat(validator.validate(agency)).isEmpty();
    }

    @Test
    void shouldRejectBlankName() {
        Agency agency = new Agency(
                "NIORT",
                " ",
                new AgencyAddress("Street", "79000", "Niort"),
                null
        );

        assertThat(validator.validate(agency))
                .extracting(violation -> violation.getPropertyPath().toString())
                .contains("name");
    }

    @Test
    void shouldRejectMissingAddress() {
        Agency agency = new Agency("NIORT", "Agence de Niort", null, null);

        assertThat(validator.validate(agency))
                .extracting(violation -> violation.getPropertyPath().toString())
                .contains("address");
    }

    @Test
    void shouldValidateNestedAddress() {
        Agency agency = new Agency(
                "NIORT",
                "Agence de Niort",
                new AgencyAddress("", "79000", "Niort"),
                null
        );

        assertThat(validator.validate(agency))
                .extracting(violation -> violation.getPropertyPath().toString())
                .contains("address.streetAddress");
    }

    @Test
    void shouldAcceptAgencyWithoutGeoLocation() {
        Agency agency = new Agency(
                "NIORT",
                "Agence de Niort",
                new AgencyAddress("Street", "79000", "Niort"),
                null
        );

        assertThat(validator.validate(agency)).isEmpty();
    }

    @Test
    void shouldRejectInvalidGeoLocation() {
        Agency agency = new Agency(
                "NIORT",
                "Agence de Niort",
                new AgencyAddress("Street", "79000", "Niort"),
                new GeoLocation(91.0, -0.4648)
        );

        assertThat(validator.validate(agency))
                .extracting(violation -> violation.getPropertyPath().toString())
                .contains("location.latitude");
    }
}