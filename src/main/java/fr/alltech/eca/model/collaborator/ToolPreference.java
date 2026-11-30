
package fr.alltech.eca.model.collaborator;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

/**
 * Represents a collaborator's preferences for an official tool.
 */
public class ToolPreference {

    @NotBlank
    private String toolId;

    private boolean visible = true;

    @Min(0)
    private int position = 0;

    public ToolPreference() {
    }

    public ToolPreference(String toolId, boolean visible, int position) {
        this.toolId = toolId;
        this.visible = visible;
        this.position = position;
    }

    public String getToolId() {
        return toolId;
    }

    public void setToolId(String toolId) {
        this.toolId = toolId;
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
