package fr.alltech.eca.service.agency;

import fr.alltech.eca.model.agency.Agency;
import fr.alltech.eca.model.agency.AgencyAddress;
import fr.alltech.eca.model.agency.GeoLocation;
import fr.alltech.eca.repository.agency.AgencyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests unitaires du service {@link AgencyService}.
 * Vérifie la récupération des agences et la délégation des opérations
 * au repository à l'aide de Mockito.
 */
@ExtendWith(MockitoExtension.class)
class AgencyServiceTest {

    @Mock
    private AgencyRepository agencyRepository;

    @InjectMocks
    private AgencyService agencyService;

    private Agency agency;

    /**
     * Initialise une agence de référence utilisée par les différents tests.
     * Elle contient une adresse et des coordonnées géographiques.
     */
    @BeforeEach
    void setUp() {
        agency = new Agency(
                "NIORT",
                "Agence de Niort",
                new AgencyAddress(
                        "10 rue Exemple",
                        "79000",
                        "Niort"
                ),
                new GeoLocation(46.3237, -0.4648)
        );
    }

    /**
     * Vérifie que le service retourne les agences fournies par le repository
     * et qu'il déclenche bien la récupération de l'ensemble des agences.
     */
    @Test
    void shouldReturnAllAgencies() {
        // Configure le repository pour retourner l'agence de référence.
        when(agencyRepository.findAll()).thenReturn(List.of(agency));

        // Appelle le service et récupère la liste des agences.
        List<Agency> result = agencyService.getAllAgencies();

        // Vérifie le contenu du résultat.
        assertThat(result).hasSize(1);
        assertThat(result.getFirst().getId()).isEqualTo("NIORT");

        // Vérifie que le service a bien interrogé le repository.
        verify(agencyRepository).findAll();
    }

    /**
     * Vérifie que le service retourne une liste vide lorsque
     * le repository ne contient aucune agence.
     */
    @Test
    void shouldReturnEmptyListWhenNoAgenciesExist() {
        // Simule un repository ne contenant aucune agence.
        when(agencyRepository.findAll()).thenReturn(List.of());

        List<Agency> result = agencyService.getAllAgencies();

        // Vérifie que le résultat est une liste vide.
        assertThat(result).isEmpty();

        verify(agencyRepository).findAll();
    }

    /**
     * Vérifie que le service retourne l'agence correspondante
     * lorsqu'un identifiant existant est fourni.
     */
    @Test
    void shouldReturnAgencyWhenIdExists() {
        // Simule la présence de l'agence dans le repository.
        when(agencyRepository.findById("NIORT"))
                .thenReturn(Optional.of(agency));

        Optional<Agency> result = agencyService.getAgencyById("NIORT");

        // Vérifie que l'agence est présente et que son nom est correct.
        assertThat(result).isPresent();
        assertThat(result.get().getName()).isEqualTo("Agence de Niort");

        verify(agencyRepository).findById("NIORT");
    }

    /**
     * Vérifie que le service retourne un Optional vide lorsqu'aucune
     * agence ne correspond à l'identifiant demandé.
     */
    @Test
    void shouldReturnEmptyWhenAgencyDoesNotExist() {
        // Simule l'absence de l'agence dans le repository.
        when(agencyRepository.findById("UNKNOWN"))
                .thenReturn(Optional.empty());

        Optional<Agency> result = agencyService.getAgencyById("UNKNOWN");

        // Vérifie qu'aucune agence n'a été retournée.
        assertThat(result).isEmpty();

        verify(agencyRepository).findById("UNKNOWN");
    }
}