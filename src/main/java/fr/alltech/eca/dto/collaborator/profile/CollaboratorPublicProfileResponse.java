package fr.alltech.eca.dto.collaborator.profile;

import fr.alltech.eca.dto.collaborator.tool.CollaboratorToolResponse;

import java.util.List;

public record CollaboratorPublicProfileResponse(
        String adIdentifier,
        String firstName,
        String lastName,
        String agencyCode,
        String presentation,
        String photoUrl,
        List<TagResponse> tags,
        List<CollaboratorToolResponse> tools
) {
}