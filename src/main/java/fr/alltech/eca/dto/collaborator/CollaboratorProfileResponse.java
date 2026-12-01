package fr.alltech.eca.dto.collaborator;

import java.util.List;

public record CollaboratorProfileResponse(
        String adIdentifier,
        String firstName,
        String lastName,
        String email,
        String agencyCode,
        String presentation,
        String photoUrl,
        boolean onboardingCompleted,
        List<TagResponse> tags,
        List<ToolPreferenceResponse> toolPreferences,
        List<PersonalToolResponse> personalTools
) {
}