package fr.alltech.eca.dto.collaborator.profile;

import org.openapitools.jackson.nullable.JsonNullable;

import java.util.List;

public record CollaboratorProfileUpdateRequest(
        JsonNullable<String> presentation,
        JsonNullable<String> photoUrl,
        List<TagUpdateRequest> addTags,
        List<TagUpdateRequest> removeTags
) {
    public CollaboratorProfileUpdateRequest {
        presentation = presentation == null
                ? JsonNullable.undefined()
                : presentation;

        photoUrl = photoUrl == null
                ? JsonNullable.undefined()
                : photoUrl;
    }
}