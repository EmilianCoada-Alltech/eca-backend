package fr.alltech.eca.model.collaborator;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

/**
 * Représente les préférences d'un collaborateur concernant un outil officiel du catalogue ECA.
 */
public class ToolPreference {

    /**
     * Identifiant de l'outil dans le catalogue officiel.
     */
    @NotBlank
    private String toolId;

    /**
     * Indique si l'outil doit être affiché sur le profil public du collaborateur.
     */
    private boolean visible = true;

    /**
     * Position de l'outil dans l'ordre d'affichage défini par le collaborateur.
     */
    @Min(0)
    private int position = 0;

    /**
     * Constructeur par défaut utilisé notamment lors de la désérialisation.
     */
    public ToolPreference() {
    }

    /**
     * Crée une préférence pour un outil officiel.
     *
     * @param toolId   identifiant de l'outil dans le catalogue
     * @param visible  indique si l'outil doit être affiché sur le profil public
     * @param position position de l'outil dans l'ordre d'affichage
     */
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