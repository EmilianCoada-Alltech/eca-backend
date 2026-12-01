package fr.alltech.eca.dto.collaborator.directory;

import java.util.List;

public record CollaboratorDirectoryResponse(
        String adIdentifier,
        String firstName,
        String lastName,
        String agencyCode,
        List<String> professions,
        String photoUrl,
        String presentation,
        List<String> solicitableTags
) {
}