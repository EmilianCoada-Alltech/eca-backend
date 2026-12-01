package fr.alltech.eca.dto.collaborator.tool;

public record PersonalToolResponse(
        String name,
        String description,
        String url,
        boolean visible,
        int position
) {
}