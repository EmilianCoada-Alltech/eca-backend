package fr.alltech.eca.model.collaborator;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

import java.util.UUID;

/**
 * Représente un outil personnel ajouté par un collaborateur à son profil ECA.
 */
public class PersonalTool {

    /**
     * Nom de l'outil personnel.
     */
    @NotBlank
    private String name;

    /**
     * Description facultative de l'outil et de son utilité.
     */
    private String description;

    /**
     * URL permettant d'accéder à l'outil personnel.
     */
    @NotBlank
    private String url;

    /**
     * Indique si l'outil est affiché sur le profil public du collaborateur.
     */
    private boolean visible = true;

    /**
     * Identifiant unique généré automatiquement lors de la création de l'outil.
     */
    private String id = UUID.randomUUID().toString();

    /**
     * Position de l'outil dans l'ordre d'affichage défini par le collaborateur.
     */
    @Min(0)
    private int position = 0;

    /**
     * Constructeur par défaut utilisé notamment lors de la désérialisation.
     */
    public PersonalTool() {
    }

    /**
     * Crée un outil personnel à partir de ses propriétés.
     *
     * @param id          identifiant unique de l'outil
     * @param name        nom de l'outil
     * @param description description de l'outil
     * @param url         URL permettant d'accéder à l'outil
     * @param visible     indique si l'outil doit être affiché sur le profil public
     * @param position    position de l'outil dans l'ordre d'affichage
     */
    public PersonalTool(String id, String name, String description, String url, boolean visible, int position) {
        this.id = id;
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

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

}