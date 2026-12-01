package fr.alltech.eca.dto.collaborator;

public record PersonalToolResponse(
        String name,
        String description,
        String url,
        boolean visible,
        int position
) {
}