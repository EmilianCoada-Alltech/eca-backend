
package fr.alltech.eca.model.collaborator;

import jakarta.validation.constraints.Min;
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

    private boolean visible = true;

    @Min(0)
    private int position = 0;

    public PersonalTool() {
    }

    public PersonalTool(String name, String description, String url, boolean visible, int position) {
        this.name = name;
        this.description = description;
        this.url = url;
        this.visible = visible;
        this.position = position;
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

    public boolean isVisible() {
        return visible;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    public int getPosition() {
        return position;
    }

    public void setPosition(int position) {
        this.position = position;
    }
}
