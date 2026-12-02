package fr.alltech.eca.controller.agency;

import fr.alltech.eca.dto.agency.AgencyResponse;
import fr.alltech.eca.mapper.agency.AgencyMapper;
import fr.alltech.eca.service.agency.AgencyService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Expose les endpoints permettant de consulter les agences.
 */
@RestController
@RequestMapping("/api/agencies")
public class AgencyController {

    private final AgencyService agencyService;
    private final AgencyMapper agencyMapper;

    public AgencyController(
            AgencyService agencyService,
            AgencyMapper agencyMapper
    ) {
        this.agencyService = agencyService;
        this.agencyMapper = agencyMapper;
    }

    /**
     * Récupère la liste de toutes les agences.
     *
     * @return la liste des agences converties en DTO de réponse
     */
    @GetMapping
    public ResponseEntity<List<AgencyResponse>> getAllAgencies() {
        List<AgencyResponse> agencies = agencyService.getAllAgencies()
                .stream()
                .map(agencyMapper::toResponse)
                .toList();

        return ResponseEntity.ok(agencies);
    }

    /**
     * Récupère une agence à partir de son identifiant.
     *
     * @param id identifiant de l'agence recherchée
     * @return les informations de l'agence si elle existe,
     * ou une réponse HTTP 404 si elle est introuvable
     */
    @GetMapping("/{id}")
    public ResponseEntity<AgencyResponse> getAgencyById(@PathVariable String id) {
        return agencyService.getAgencyById(id)
                .map(agencyMapper::toResponse)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}