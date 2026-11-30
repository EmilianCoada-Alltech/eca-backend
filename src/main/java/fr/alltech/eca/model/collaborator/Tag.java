package fr.alltech.eca.model.collaborator;

import jakarta.validation.constraints.NotBlank;

/**
 * Represents a typed tag associated with a collaborator.
 */
public class Tag {

    @NotBlank
    private String type;

    @NotBlank
    private String value;

    public Tag() {
    }

    public Tag(String type, String value) {
        this.type = type;
        this.value = value;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }
}
