package fr.alltech.eca.dto.collaborator.profile;

import fr.alltech.eca.dto.collaborator.tool.CollaboratorToolResponse;

import java.util.List;

public record CollaboratorPersonalProfileResponse(
        String adIdentifier,
        String firstName,
        String lastName,
        String email,
        String agencyCode,
        String presentation,
        String photoUrl,
        boolean onboardingCompleted,
        List<TagResponse> tags,
        List<CollaboratorToolResponse> tools
) {
}
