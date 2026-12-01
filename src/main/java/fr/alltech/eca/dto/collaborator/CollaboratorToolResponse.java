package fr.alltech.eca.dto.collaborator;

public record CollaboratorToolResponse(
        String type,
        String toolId,
        String name,
        String description,
        String url,
        boolean visible,
        int position
) {
}
