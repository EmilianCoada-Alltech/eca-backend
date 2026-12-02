package fr.alltech.eca.model.agency;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests unitaires des contraintes de validation d'une agence.
 *
 * <p>Vérifie la validation des informations obligatoires, de l'adresse associée
 * et de la géolocalisation éventuelle.</p>
 */
class AgencyTest {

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
     * Vérifie qu'une agence disposant de toutes les informations valides est acceptée.
     *
     * <p>Aucune violation de contrainte ne doit être retournée.</p>
     */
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

    /**
     * Vérifie qu'une agence dont le nom ne contient que des espaces est rejetée.
     *
     * <p>La violation doit concerner le champ {@code name}.</p>
     */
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

    /**
     * Vérifie qu'une agence sans adresse est rejetée.
     *
     * <p>La violation doit concerner le champ {@code address}.</p>
     */
    @Test
    void shouldRejectMissingAddress() {
        Agency agency = new Agency("NIORT", "Agence de Niort", null, null);

        assertThat(validator.validate(agency))
                .extracting(violation -> violation.getPropertyPath().toString())
                .contains("address");
    }

    /**
     * Vérifie que les contraintes de validation de l'adresse sont également
     * appliquées lorsque celle-ci est intégrée à une agence.
     *
     * <p>Une adresse dont la rue est vide doit produire une violation sur
     * {@code address.streetAddress}.</p>
     */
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

    /**
     * Vérifie qu'une agence sans coordonnées géographiques reste valide.
     *
     * <p>La géolocalisation est facultative.</p>
     */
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

    /**
     * Vérifie que les coordonnées géographiques sont validées lorsqu'elles sont présentes.
     *
     * <p>Une latitude supérieure à la limite autorisée doit produire une violation
     * sur {@code location.latitude}.</p>
     */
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