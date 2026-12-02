
package fr.alltech.eca.dto.collaborator.tool;

import tools.jackson.databind.JsonNode;

public record PersonalToolUpdateRequest(
        JsonNode name,
        JsonNode description,
        JsonNode url,
        JsonNode visible,
        JsonNode position
) {
}
