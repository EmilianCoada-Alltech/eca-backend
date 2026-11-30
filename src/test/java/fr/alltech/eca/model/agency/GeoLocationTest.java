package fr.alltech.eca.model.agency;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class GeoLocationTest {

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
    void shouldAcceptValidCoordinates() {
        GeoLocation location = new GeoLocation(46.3237, -0.4648);

        assertThat(validator.validate(location)).isEmpty();
    }

    @Test
    void shouldRejectMissingLatitude() {
        GeoLocation location = new GeoLocation(null, -0.4648);

        assertThat(validator.validate(location))
                .extracting(violation -> violation.getPropertyPath().toString())
                .contains("latitude");
    }

    @Test
    void shouldRejectMissingLongitude() {
        GeoLocation location = new GeoLocation(46.3237, null);

        assertThat(validator.validate(location))
                .extracting(violation -> violation.getPropertyPath().toString())
                .contains("longitude");
    }

    @Test
    void shouldRejectLatitudeBelowMinimum() {
        GeoLocation location = new GeoLocation(-90.1, 0.0);

        assertThat(validator.validate(location))
                .extracting(violation -> violation.getPropertyPath().toString())
                .contains("latitude");
    }

    @Test
    void shouldRejectLatitudeAboveMaximum() {
        GeoLocation location = new GeoLocation(90.1, 0.0);

        assertThat(validator.validate(location))
                .extracting(violation -> violation.getPropertyPath().toString())
                .contains("latitude");
    }

    @Test
    void shouldRejectLongitudeBelowMinimum() {
        GeoLocation location = new GeoLocation(0.0, -180.1);

        assertThat(validator.validate(location))
                .extracting(violation -> violation.getPropertyPath().toString())
                .contains("longitude");
    }

    @Test
    void shouldRejectLongitudeAboveMaximum() {
        GeoLocation location = new GeoLocation(0.0, 180.1);

        assertThat(validator.validate(location))
                .extracting(violation -> violation.getPropertyPath().toString())
                .contains("longitude");
    }

    @Test
    void shouldAcceptCoordinatesAtBoundaries() {
        GeoLocation location = new GeoLocation(90.0, 180.0);

        assertThat(validator.validate(location)).isEmpty();
    }
}