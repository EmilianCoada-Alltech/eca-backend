package fr.alltech.eca.dto.collaborator.tool;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ToolPreferenceUpdateRequest(
        @NotBlank String toolId,
        @NotNull Boolean visible,
        @NotNull @Min(0) Integer position
) {
}