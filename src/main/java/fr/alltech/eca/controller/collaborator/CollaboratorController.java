package fr.alltech.eca.controller.collaborator;

import fr.alltech.eca.dto.collaborator.CollaboratorPersonalProfileResponse;
import fr.alltech.eca.dto.collaborator.CollaboratorPublicProfileResponse;
import fr.alltech.eca.service.collaborator.CollaboratorService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
@RequestMapping("/api/collaborators")
public class CollaboratorController {

    private final CollaboratorService collaboratorService;

    public CollaboratorController(CollaboratorService collaboratorService) {
        this.collaboratorService = collaboratorService;
    }

    @GetMapping("/me")
    public CollaboratorPersonalProfileResponse getMyProfile(Principal principal) {
        String adIdentifier = principal.getName();

        return collaboratorService.getCollaboratorProfile(adIdentifier);
    }

    @GetMapping("/{id}")
    public CollaboratorPublicProfileResponse getCollaboratorPublicProfile(
            @PathVariable String id
    ) {
        return collaboratorService.getCollaboratorPublicProfile(id);
    }
}