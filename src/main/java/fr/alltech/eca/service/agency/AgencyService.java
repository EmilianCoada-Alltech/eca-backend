package fr.alltech.eca.service.agency;

import fr.alltech.eca.model.agency.Agency;
import fr.alltech.eca.repository.agency.AgencyRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AgencyService {

    private final AgencyRepository agencyRepository;

    public AgencyService(AgencyRepository agencyRepository) {
        this.agencyRepository = agencyRepository;
    }

    public List<Agency> getAllAgencies() {
        return agencyRepository.findAll();
    }

    public Optional<Agency> getAgencyById(String id) {
        return agencyRepository.findById(id);
    }
}