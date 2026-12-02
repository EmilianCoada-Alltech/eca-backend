package fr.alltech.eca.service.agency;

import fr.alltech.eca.model.agency.Agency;
import fr.alltech.eca.repository.agency.AgencyRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Gère les opérations métier liées aux agences.
 * S'appuie sur AgencyRepository pour accéder aux données stockées dans MongoDB.
 */
@Service
public class AgencyService {

    private final AgencyRepository agencyRepository;

    /**
     * Initialise le service avec le repository des agences.
     *
     * @param agencyRepository repository utilisé pour accéder aux données des agences
     */
    public AgencyService(AgencyRepository agencyRepository) {
        this.agencyRepository = agencyRepository;
    }

    /**
     * Récupère l'ensemble des agences enregistrées.
     *
     * @return liste de toutes les agences
     */
    public List<Agency> getAllAgencies() {
        return agencyRepository.findAll();
    }

    /**
     * Recherche une agence à partir de son identifiant.
     *
     * @param id identifiant de l'agence recherchée
     * @return Optional contenant l'agence si elle existe, ou vide dans le cas contraire
     */
    public Optional<Agency> getAgencyById(String id) {
        return agencyRepository.findById(id);
    }
}