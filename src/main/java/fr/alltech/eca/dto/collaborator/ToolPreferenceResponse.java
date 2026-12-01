package fr.alltech.eca.dto.collaborator;

public record ToolPreferenceResponse(
        String toolId,
        boolean visible,
        int position
) {
}