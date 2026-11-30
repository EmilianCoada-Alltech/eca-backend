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

@ExtendWith(MockitoExtension.class)
class AgencyServiceTest {

    @Mock
    private AgencyRepository agencyRepository;

    @InjectMocks
    private AgencyService agencyService;

    private Agency agency;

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

    @Test
    void shouldReturnAllAgencies() {
        when(agencyRepository.findAll()).thenReturn(List.of(agency));

        List<Agency> result = agencyService.getAllAgencies();

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().getId()).isEqualTo("NIORT");

        verify(agencyRepository).findAll();
    }

    @Test
    void shouldReturnEmptyListWhenNoAgenciesExist() {
        when(agencyRepository.findAll()).thenReturn(List.of());

        List<Agency> result = agencyService.getAllAgencies();

        assertThat(result).isEmpty();

        verify(agencyRepository).findAll();
    }

    @Test
    void shouldReturnAgencyWhenIdExists() {
        when(agencyRepository.findById("NIORT"))
                .thenReturn(Optional.of(agency));

        Optional<Agency> result = agencyService.getAgencyById("NIORT");

        assertThat(result).isPresent();
        assertThat(result.get().getName()).isEqualTo("Agence de Niort");

        verify(agencyRepository).findById("NIORT");
    }

    @Test
    void shouldReturnEmptyWhenAgencyDoesNotExist() {
        when(agencyRepository.findById("UNKNOWN"))
                .thenReturn(Optional.empty());

        Optional<Agency> result = agencyService.getAgencyById("UNKNOWN");

        assertThat(result).isEmpty();

        verify(agencyRepository).findById("UNKNOWN");
    }
}