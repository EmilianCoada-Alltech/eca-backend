package fr.alltech.eca.model.agency;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests unitaires des contraintes de validation des coordonnées géographiques.
 *
 * <p>Vérifie la présence et les limites autorisées pour la latitude et la longitude.</p>
 */
class GeoLocationTest {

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
     * Vérifie que des coordonnées géographiques valides sont acceptées.
     *
     * <p>Aucune violation de contrainte ne doit être retournée.</p>
     */
    @Test
    void shouldAcceptValidCoordinates() {
        GeoLocation location = new GeoLocation(46.3237, -0.4648);

        assertThat(validator.validate(location)).isEmpty();
    }

    /**
     * Vérifie que l'absence de latitude est rejetée.
     *
     * <p>La violation doit concerner le champ {@code latitude}.</p>
     */
    @Test
    void shouldRejectMissingLatitude() {
        GeoLocation location = new GeoLocation(null, -0.4648);

        assertThat(validator.validate(location))
                .extracting(violation -> violation.getPropertyPath().toString())
                .contains("latitude");
    }

    /**
     * Vérifie que l'absence de longitude est rejetée.
     *
     * <p>La violation doit concerner le champ {@code longitude}.</p>
     */
    @Test
    void shouldRejectMissingLongitude() {
        GeoLocation location = new GeoLocation(46.3237, null);

        assertThat(validator.validate(location))
                .extracting(violation -> violation.getPropertyPath().toString())
                .contains("longitude");
    }

    /**
     * Vérifie qu'une latitude inférieure à la limite minimale autorisée est rejetée.
     */
    @Test
    void shouldRejectLatitudeBelowMinimum() {
        GeoLocation location = new GeoLocation(-90.1, 0.0);

        assertThat(validator.validate(location))
                .extracting(violation -> violation.getPropertyPath().toString())
                .contains("latitude");
    }

    /**
     * Vérifie qu'une latitude supérieure à la limite maximale autorisée est rejetée.
     */
    @Test
    void shouldRejectLatitudeAboveMaximum() {
        GeoLocation location = new GeoLocation(90.1, 0.0);

        assertThat(validator.validate(location))
                .extracting(violation -> violation.getPropertyPath().toString())
                .contains("latitude");
    }

    /**
     * Vérifie qu'une longitude inférieure à la limite minimale autorisée est rejetée.
     */
    @Test
    void shouldRejectLongitudeBelowMinimum() {
        GeoLocation location = new GeoLocation(0.0, -180.1);

        assertThat(validator.validate(location))
                .extracting(violation -> violation.getPropertyPath().toString())
                .contains("longitude");
    }

    /**
     * Vérifie qu'une longitude supérieure à la limite maximale autorisée est rejetée.
     */
    @Test
    void shouldRejectLongitudeAboveMaximum() {
        GeoLocation location = new GeoLocation(0.0, 180.1);

        assertThat(validator.validate(location))
                .extracting(violation -> violation.getPropertyPath().toString())
                .contains("longitude");
    }

    /**
     * Vérifie que les valeurs situées exactement aux limites autorisées sont acceptées.
     *
     * <p>La latitude de 90° et la longitude de 180° ne doivent produire aucune violation.</p>
     */
    @Test
    void shouldAcceptCoordinatesAtBoundaries() {
        GeoLocation location = new GeoLocation(90.0, 180.0);

        assertThat(validator.validate(location)).isEmpty();
    }
}