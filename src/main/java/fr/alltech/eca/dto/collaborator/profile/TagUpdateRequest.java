package fr.alltech.eca.dto.collaborator.profile;

import jakarta.validation.constraints.NotBlank;

public record TagUpdateRequest(
        @NotBlank String type,
        @NotBlank String value
) {
}