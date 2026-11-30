
package fr.alltech.eca.model.collaborator;

import jakarta.validation.constraints.NotBlank;

/**
 * Represents a personal tool added by a collaborator.
 */
public class PersonalTool {

    @NotBlank
    private String name;

    private String description;

    @NotBlank
    private String url;

    public PersonalTool() {
    }

    public PersonalTool(String name, String description, String url) {
        this.name = name;
        this.description = description;
        this.url = url;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }
}
