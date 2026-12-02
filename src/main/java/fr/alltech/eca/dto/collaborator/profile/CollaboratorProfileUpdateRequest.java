package fr.alltech.eca.dto.collaborator.profile;

import tools.jackson.databind.JsonNode;

import java.util.List;

public record CollaboratorProfileUpdateRequest(
        JsonNode presentation,
        JsonNode photoUrl,
        List<TagUpdateRequest> addTags,
        List<TagUpdateRequest> removeTags
) {
}