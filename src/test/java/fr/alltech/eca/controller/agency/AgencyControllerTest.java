package fr.alltech.eca.controller.agency;

import fr.alltech.eca.dto.agency.AgencyAddressResponse;
import fr.alltech.eca.dto.agency.AgencyResponse;
import fr.alltech.eca.dto.agency.GeoLocationResponse;
import fr.alltech.eca.mapper.agency.AgencyMapper;
import fr.alltech.eca.model.agency.Agency;
import fr.alltech.eca.model.agency.AgencyAddress;
import fr.alltech.eca.model.agency.GeoLocation;
import fr.alltech.eca.service.agency.AgencyService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests d'intégration du contrôleur des agences.
 * Vérifie les réponses HTTP et le contenu JSON des endpoints à l'aide de MockMvc.
 */
@WebMvcTest(AgencyController.class)
class AgencyControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AgencyService agencyService;

    @MockitoBean
    private AgencyMapper agencyMapper;

    /**
     * Vérifie que la récupération de toutes les agences retourne une réponse HTTP 200
     * contenant les informations attendues d'une agence.
     */
    @Test
    void shouldReturnAllAgencies() throws Exception {
        Agency agency = new Agency(
                "NIORT",
                "Agence de Niort",
                new AgencyAddress("10 rue Exemple", "79000", "Niort"),
                new GeoLocation(46.3237, -0.4648)
        );

        AgencyResponse response = new AgencyResponse(
                "NIORT",
                "Agence de Niort",
                new AgencyAddressResponse("10 rue Exemple", "79000", "Niort"),
                new GeoLocationResponse(46.3237, -0.4648)
        );

        // Simule la récupération de l'agence et sa conversion en objet de réponse.
        when(agencyService.getAllAgencies()).thenReturn(List.of(agency));
        when(agencyMapper.toResponse(agency)).thenReturn(response);

        mockMvc.perform(get("/api/agencies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("NIORT"))
                .andExpect(jsonPath("$[0].name").value("Agence de Niort"))
                .andExpect(jsonPath("$[0].address.city").value("Niort"))
                .andExpect(jsonPath("$[0].location.latitude").value(46.3237));
    }

    /**
     * Vérifie que la récupération des agences retourne une liste vide
     * lorsque le service ne trouve aucune agence.
     */
    @Test
    void shouldReturnEmptyListWhenNoAgenciesExist() throws Exception {
        when(agencyService.getAllAgencies()).thenReturn(List.of());

        mockMvc.perform(get("/api/agencies"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    /**
     * Vérifie que la récupération d'une agence existante retourne une réponse HTTP 200
     * et que les champs facultatifs absents ne sont pas présents dans le JSON.
     */
    @Test
    void shouldReturnAgencyWhenIdExists() throws Exception {
        Agency agency = new Agency(
                "NIORT",
                "Agence de Niort",
                new AgencyAddress("10 rue Exemple", "79000", "Niort"),
                null
        );

        AgencyResponse response = new AgencyResponse(
                "NIORT",
                "Agence de Niort",
                new AgencyAddressResponse("10 rue Exemple", "79000", "Niort"),
                null
        );

        // Simule la recherche de l'agence par identifiant et sa conversion en réponse.
        when(agencyService.getAgencyById("NIORT")).thenReturn(Optional.of(agency));
        when(agencyMapper.toResponse(agency)).thenReturn(response);

        mockMvc.perform(get("/api/agencies/NIORT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("NIORT"))
                .andExpect(jsonPath("$.name").value("Agence de Niort"))
                .andExpect(jsonPath("$.location").doesNotExist());
    }

    /**
     * Vérifie que la récupération d'une agence inexistante retourne une réponse HTTP 404.
     */
    @Test
    void shouldReturnNotFoundWhenAgencyDoesNotExist() throws Exception {
        when(agencyService.getAgencyById("UNKNOWN")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/agencies/UNKNOWN"))
                .andExpect(status().isNotFound());
    }
}