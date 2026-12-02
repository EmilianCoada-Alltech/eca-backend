package fr.alltech.eca.controller.collaborator;

import fr.alltech.eca.dto.collaborator.directory.CollaboratorDirectoryResponse;
import fr.alltech.eca.dto.collaborator.profile.CollaboratorPersonalProfileResponse;
import fr.alltech.eca.dto.collaborator.profile.CollaboratorProfileUpdateRequest;
import fr.alltech.eca.dto.collaborator.profile.CollaboratorPublicProfileResponse;
import fr.alltech.eca.dto.collaborator.tool.CollaboratorToolResponse;
import fr.alltech.eca.dto.collaborator.tool.PersonalToolUpdateRequest;
import fr.alltech.eca.dto.collaborator.tool.ToolPreferenceUpdateRequest;
import fr.alltech.eca.dto.tool.PersonalToolCreateRequest;
import fr.alltech.eca.service.collaborator.CollaboratorService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/collaborators")
public class CollaboratorController {

    private final CollaboratorService collaboratorService;

    public CollaboratorController(CollaboratorService collaboratorService) {
        this.collaboratorService = collaboratorService;
    }

    @GetMapping("/me")
    public CollaboratorPersonalProfileResponse getMyProfile(Principal principal) {
        String adIdentifier = principal != null
                ? principal.getName()
                : "cxavier";

        return collaboratorService.getCollaboratorPersonalProfile(adIdentifier);
    }

    @GetMapping("/search")
    public List<CollaboratorDirectoryResponse> searchCollaborators(
            @RequestParam(defaultValue = "") String q
    ) {
        return collaboratorService.searchCollaborators(q);
    }

    @GetMapping("/{id}")
    public CollaboratorPublicProfileResponse getCollaboratorPublicProfile(
            @PathVariable String id
    ) {
        return collaboratorService.getCollaboratorPublicProfile(id);
    }

    @PatchMapping("/me")
    public CollaboratorPersonalProfileResponse updateMyProfile(
            Principal principal,
            @Valid @RequestBody CollaboratorProfileUpdateRequest request
    ) {
        String adIdentifier = principal != null
                ? principal.getName()
                : "cxavier";

        return collaboratorService.updateMyProfile(adIdentifier, request);
    }

    @PostMapping("/me/personal-tools")
    public CollaboratorToolResponse addPersonalTool(
            Principal principal,
            @Valid @RequestBody PersonalToolCreateRequest request
    ) {
        String adIdentifier = principal != null
                ? principal.getName()
                : "cxavier";

        return collaboratorService.addPersonalTool(adIdentifier, request);
    }

    @PatchMapping("/me/personal-tools/{toolId}")
    public CollaboratorToolResponse updatePersonalTool(
            Principal principal,
            @PathVariable String toolId,
            @Valid @RequestBody PersonalToolUpdateRequest request
    ) {
        String adIdentifier = principal != null
                ? principal.getName()
                : "cxavier";

        return collaboratorService.updatePersonalTool(
                adIdentifier,
                toolId,
                request
        );
    }

    @DeleteMapping("/me/personal-tools/{toolId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePersonalTool(
            Principal principal,
            @PathVariable String toolId
    ) {

        String adIdentifier = principal != null
                ? principal.getName()
                : "cxavier";

        collaboratorService.deletePersonalTool(adIdentifier, toolId);
    }

    @PutMapping("/me/tool-preferences")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateToolPreferences(
            Principal principal,
            @Valid @RequestBody List<@Valid ToolPreferenceUpdateRequest> requests
    ) {
        String adIdentifier = principal != null
                ? principal.getName()
                : "cxavier";

        collaboratorService.updateToolPreferences(
                adIdentifier,
                requests
        );
    }
}