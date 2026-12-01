package fr.alltech.eca.dto.collaborator.tool;

import org.openapitools.jackson.nullable.JsonNullable;

public record PersonalToolUpdateRequest(
        JsonNullable<String> name,
        JsonNullable<String> description,
        JsonNullable<String> url,
        JsonNullable<Boolean> visible,
        JsonNullable<Integer> position
) {
    public PersonalToolUpdateRequest {
        name = name == null ? JsonNullable.undefined() : name;
        description = description == null ? JsonNullable.undefined() : description;
        url = url == null ? JsonNullable.undefined() : url;
        visible = visible == null ? JsonNullable.undefined() : visible;
        position = position == null ? JsonNullable.undefined() : position;
    }
}