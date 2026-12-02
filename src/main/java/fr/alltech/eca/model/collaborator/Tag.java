package fr.alltech.eca.model.collaborator;

import jakarta.validation.constraints.NotBlank;

/**
 * Représente un tag typé associé au profil d'un collaborateur.
 * Les tags permettent de catégoriser les informations du profil,
 * notamment les professions, les clients, les missions et les sujets de sollicitation.
 */
public class Tag {

    /**
     * Catégorie du tag (profession, client, mission ou sujet de sollicitation).
     */
    @NotBlank
    private String type;

    /**
     * Valeur associée à la catégorie du tag.
     */
    @NotBlank
    private String value;

    /**
     * Constructeur par défaut utilisé notamment lors de la désérialisation.
     */
    public Tag() {
    }

    /**
     * Crée un tag à partir de sa catégorie et de sa valeur.
     *
     * @param type  catégorie du tag
     * @param value valeur associée au tag
     */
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