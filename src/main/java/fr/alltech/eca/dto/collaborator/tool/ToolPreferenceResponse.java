package fr.alltech.eca.dto.collaborator.tool;

public record ToolPreferenceResponse(
        String toolId,
        boolean visible,
        int position
) {
}