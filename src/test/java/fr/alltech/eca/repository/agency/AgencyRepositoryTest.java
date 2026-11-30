
package fr.alltech.eca.repository.agency;

import fr.alltech.eca.model.agency.Agency;
import fr.alltech.eca.model.agency.AgencyAddress;
import fr.alltech.eca.model.agency.GeoLocation;
import fr.alltech.eca.repository.AgencyRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.mongodb.test.autoconfigure.DataMongoTest;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests d'intégration du repository Agency.
 * Vérifie la persistance et la récupération des informations
 * relatives aux agences dans MongoDB.
 */
@DataMongoTest
class AgencyRepositoryTest {

    @Autowired
    private AgencyRepository agencyRepository;

    /**
     * Supprime les données de la collection après chaque test
     * afin d'éviter toute interférence entre les exécutions.
     */
    @AfterEach
    void cleanUp() {
        agencyRepository.deleteAll();
    }

    /**
     * Vérifie qu'une agence peut être enregistrée puis récupérée
     * avec son identifiant, son adresse et ses coordonnées GPS.
     */
    @Test
    void shouldSaveAndRetrieveAgency() {

        // Préparation
        AgencyAddress address = new AgencyAddress(
                "7 Esp. de la République",
                "79000",
                "Niort"
        );

        GeoLocation location = new GeoLocation(
                46.3237,
                -0.4648
        );

        Agency agency = new Agency(
                "NIORT",
                "Agence de Niort",
                address,
                location
        );

        // Exécution
        Agency savedAgency = agencyRepository.save(agency);

        Optional<Agency> result =
                agencyRepository.findById("NIORT");

        // Vérification
        assertThat(savedAgency.getId()).isEqualTo("NIORT");
        assertThat(result).isPresent();

        Agency retrievedAgency = result.orElseThrow();

        assertThat(retrievedAgency.getName())
                .isEqualTo("Agence de Niort");

        assertThat(retrievedAgency.getAddress())
                .isNotNull();

        assertThat(retrievedAgency.getAddress().getStreetAddress())
                .isEqualTo("7 Esp. de la République");

        assertThat(retrievedAgency.getAddress().getPostalCode())
                .isEqualTo("79000");

        assertThat(retrievedAgency.getAddress().getCity())
                .isEqualTo("Niort");

        assertThat(retrievedAgency.getLocation())
                .isNotNull();

        assertThat(retrievedAgency.getLocation().getLatitude())
                .isEqualTo(46.3237);

        assertThat(retrievedAgency.getLocation().getLongitude())
                .isEqualTo(-0.4648);
    }

    /**
     * Vérifie qu'une agence peut être enregistrée sans coordonnées GPS.
     */
    @Test
    void shouldSaveAgencyWithoutGeoLocation() {

        AgencyAddress address = new AgencyAddress(
                "7 Esp. de la République",
                "79000",
                "Niort"
        );

        Agency agency = new Agency(
                "NIORT",
                "Agence de Niort",
                address,
                null
        );

        Agency savedAgency = agencyRepository.save(agency);

        Optional<Agency> result =
                agencyRepository.findById("NIORT");

        assertThat(result).isPresent();
        assertThat(result.orElseThrow().getLocation()).isNull();
        assertThat(savedAgency.getId()).isEqualTo("NIORT");
    }
}
