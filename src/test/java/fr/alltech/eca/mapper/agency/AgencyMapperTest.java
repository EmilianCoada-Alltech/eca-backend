package fr.alltech.eca.mapper.agency;

import fr.alltech.eca.dto.agency.AgencyResponse;
import fr.alltech.eca.model.agency.Agency;
import fr.alltech.eca.model.agency.AgencyAddress;
import fr.alltech.eca.model.agency.GeoLocation;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests unitaires du mapper des agences.
 *
 * <p>Vérifie la conversion d'une entité {@link Agency} en {@link AgencyResponse},
 * notamment la gestion de l'adresse, de la géolocalisation et des valeurs nulles.</p>
 */
class AgencyMapperTest {

    private final AgencyMapper agencyMapper = new AgencyMapper();

    /**
     * Vérifie la conversion d'une agence disposant d'une adresse et de coordonnées géographiques.
     *
     * <p>Les propriétés de l'agence et les coordonnées doivent être correctement
     * reproduites dans l'objet de réponse.</p>
     */
    @Test
    void shouldMapAgencyWithLocationToResponse() {
        Agency agency = new Agency(
                "NIORT",
                "Agence de Niort",
                new AgencyAddress("10 rue Exemple", "79000", "Niort"),
                new GeoLocation(46.3237, -0.4648)
        );

        AgencyResponse result = agencyMapper.toResponse(agency);

        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo("NIORT");
        assertThat(result.name()).isEqualTo("Agence de Niort");

        assertThat(result.address().streetAddress()).isEqualTo("10 rue Exemple");
        assertThat(result.address().postalCode()).isEqualTo("79000");
        assertThat(result.address().city()).isEqualTo("Niort");

        assertThat(result.location().latitude()).isEqualTo(46.3237);
        assertThat(result.location().longitude()).isEqualTo(-0.4648);
    }

    /**
     * Vérifie la conversion d'une agence sans coordonnées géographiques.
     *
     * <p>L'absence de géolocalisation doit être conservée dans l'objet de réponse,
     * sans empêcher la conversion des autres propriétés.</p>
     */
    @Test
    void shouldMapAgencyWithoutLocationToResponse() {
        Agency agency = new Agency(
                "NANTES",
                "Agence de Nantes",
                new AgencyAddress("5 rue Exemple", "44000", "Nantes"),
                null
        );

        AgencyResponse result = agencyMapper.toResponse(agency);

        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo("NANTES");
        assertThat(result.location()).isNull();
    }

    /**
     * Vérifie que le mapper retourne null lorsqu'aucune agence n'est fournie.
     */
    @Test
    void shouldReturnNullWhenAgencyIsNull() {
        AgencyResponse result = agencyMapper.toResponse(null);

        assertThat(result).isNull();
    }
}