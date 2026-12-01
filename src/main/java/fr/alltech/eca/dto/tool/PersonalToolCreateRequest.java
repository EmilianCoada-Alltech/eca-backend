package fr.alltech.eca.dto.tool;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record PersonalToolCreateRequest(

        @NotBlank
        String name,

        String description,

        @NotBlank
        String url,

        Boolean visible,

        @Min(0)
        Integer position
) {
}