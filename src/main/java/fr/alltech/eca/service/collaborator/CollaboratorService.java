package fr.alltech.eca.service.collaborator;

import fr.alltech.eca.exception.CollaboratorNotFoundException;
import fr.alltech.eca.model.collaborator.Collaborator;
import fr.alltech.eca.repository.collaborator.CollaboratorRepository;
import org.springframework.stereotype.Service;

@Service
public class CollaboratorService {

    private final CollaboratorRepository collaboratorRepository;

    public CollaboratorService(CollaboratorRepository collaboratorRepository) {
        this.collaboratorRepository = collaboratorRepository;
    }

    public Collaborator getCollaboratorById(String adIdentifier) {
        return collaboratorRepository.findById(adIdentifier)
                .orElseThrow(() -> new CollaboratorNotFoundException(adIdentifier));
    }
}