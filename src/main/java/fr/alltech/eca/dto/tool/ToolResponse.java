package fr.alltech.eca.dto.tool;

public record ToolResponse(
        String id,
        String name,
        String description,
        String url
) {
}
