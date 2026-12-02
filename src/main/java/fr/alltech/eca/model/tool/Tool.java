package fr.alltech.eca.model.tool;

import jakarta.validation.constraints.NotBlank;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Représente un outil officiel disponible dans le catalogue ECA.
 * Les outils sont enregistrés dans la collection MongoDB "tools".
 */
@Document(collection = "tools")
public class Tool {

    /**
     * Identifiant unique de l'outil.
     */
    @Id
    @NotBlank
    private String id;

    /**
     * Nom de l'outil affiché dans le catalogue.
     */
    @NotBlank
    private String name;

    /**
     * Description facultative présentant l'utilité ou les fonctionnalités de l'outil.
     */
    private String description;

    /**
     * Adresse URL permettant d'accéder à l'outil.
     */
    @NotBlank
    private String url;

    /**
     * Constructeur par défaut utilisé notamment lors de la désérialisation.
     */
    public Tool() {
    }

    /**
     * Crée un outil avec ses informations principales.
     *
     * @param id          identifiant unique de l'outil
     * @param name        nom de l'outil
     * @param description description de l'outil
     * @param url         adresse URL permettant d'accéder à l'outil
     */
    public Tool(String id, String name, String description, String url) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.url = url;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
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