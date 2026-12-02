package fr.alltech.eca.model.agency;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests unitaires des contraintes de validation de l'adresse d'une agence.
 *
 * <p>Vérifie que les champs obligatoires de {@link AgencyAddress} sont correctement
 * contrôlés par Jakarta Bean Validation.</p>
 */
class AgencyAddressTest {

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
     * Vérifie qu'une adresse complète et correctement renseignée est acceptée.
     *
     * <p>Aucune violation de contrainte ne doit être retournée.</p>
     */
    @Test
    void shouldAcceptValidAddress() {
        AgencyAddress address = new AgencyAddress(
                "7 Esp. de la République",
                "79000",
                "Niort"
        );

        assertThat(validator.validate(address)).isEmpty();
    }

    /**
     * Vérifie qu'une adresse dont la rue est vide est rejetée.
     *
     * <p>La violation doit concerner le champ {@code streetAddress}.</p>
     */
    @Test
    void shouldRejectBlankStreetAddress() {
        AgencyAddress address = new AgencyAddress("", "79000", "Niort");

        assertThat(validator.validate(address))
                .extracting(violation -> violation.getPropertyPath().toString())
                .contains("streetAddress");
    }

    /**
     * Vérifie qu'une adresse dont le code postal ne contient que des espaces
     * est rejetée.
     *
     * <p>La violation doit concerner le champ {@code postalCode}.</p>
     */
    @Test
    void shouldRejectBlankPostalCode() {
        AgencyAddress address = new AgencyAddress(
                "7 Esp. de la République", " ", "Niort"
        );

        assertThat(validator.validate(address))
                .extracting(violation -> violation.getPropertyPath().toString())
                .contains("postalCode");
    }

    /**
     * Vérifie qu'une adresse dont la ville est vide est rejetée.
     *
     * <p>La violation doit concerner le champ {@code city}.</p>
     */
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