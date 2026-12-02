package fr.alltech.eca.repository.agency;

import fr.alltech.eca.model.agency.Agency;
import fr.alltech.eca.model.agency.AgencyAddress;
import fr.alltech.eca.model.agency.GeoLocation;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.mongodb.test.autoconfigure.DataMongoTest;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests d'intégration du repository {@link AgencyRepository}.
 * Vérifie la persistance et la récupération des agences dans MongoDB,
 * notamment de leurs adresses et de leurs coordonnées géographiques.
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

        // Préparation des données de l'agence à enregistrer.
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

        // Enregistrement de l'agence dans MongoDB.
        Agency savedAgency = agencyRepository.save(agency);

        // Recherche de l'agence à partir de son identifiant.
        Optional<Agency> result =
                agencyRepository.findById("NIORT");

        // Vérification de l'identifiant et de la présence du résultat.
        assertThat(savedAgency.getId()).isEqualTo("NIORT");
        assertThat(result).isPresent();

        Agency retrievedAgency = result.orElseThrow();

        // Vérification des informations de l'agence récupérée.
        assertThat(retrievedAgency.getName())
                .isEqualTo("Agence de Niort");

        // Vérification de l'adresse enregistrée.
        assertThat(retrievedAgency.getAddress())
                .isNotNull();

        assertThat(retrievedAgency.getAddress().getStreetAddress())
                .isEqualTo("7 Esp. de la République");

        assertThat(retrievedAgency.getAddress().getPostalCode())
                .isEqualTo("79000");

        assertThat(retrievedAgency.getAddress().getCity())
                .isEqualTo("Niort");

        // Vérification de la persistance des coordonnées géographiques.
        assertThat(retrievedAgency.getLocation())
                .isNotNull();

        assertThat(retrievedAgency.getLocation().getLatitude())
                .isEqualTo(46.3237);

        assertThat(retrievedAgency.getLocation().getLongitude())
                .isEqualTo(-0.4648);
    }

    /**
     * Vérifie qu'une agence peut être enregistrée et récupérée
     * même lorsque ses coordonnées GPS ne sont pas renseignées.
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

        // Enregistrement puis récupération de l'agence sans coordonnées GPS.
        Agency savedAgency = agencyRepository.save(agency);

        Optional<Agency> result =
                agencyRepository.findById("NIORT");

        // Vérification de la persistance et de l'absence de coordonnées GPS.
        assertThat(result).isPresent();
        assertThat(result.orElseThrow().getLocation()).isNull();
        assertThat(savedAgency.getId()).isEqualTo("NIORT");
    }
}