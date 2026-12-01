package fr.alltech.eca.service.collaborator;

import fr.alltech.eca.model.collaborator.Collaborator;
import fr.alltech.eca.repository.collaborator.CollaboratorRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CollaboratorService {

    private final CollaboratorRepository collaboratorRepository;

    public CollaboratorService(CollaboratorRepository collaboratorRepository) {
        this.collaboratorRepository = collaboratorRepository;
    }

    public List<Collaborator> getAllCollaborators() {
        Sort sort = Sort.by(
                Sort.Order.asc("lastName"),
                Sort.Order.asc("firstName")
        );

        return collaboratorRepository.findAll(sort);
    }

    public Optional<Collaborator> findById(String adIdentifier) {
        return collaboratorRepository.findById(adIdentifier);
    }
}