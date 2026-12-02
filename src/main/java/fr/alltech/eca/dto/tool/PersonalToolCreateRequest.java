package fr.alltech.eca.dto.tool;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

/**
 * Représente les données nécessaires à la création d'un outil personnel
 * par un collaborateur.
 *
 * @param name        nom de l'outil personnel
 * @param description description de l'outil
 * @param url         URL permettant d'accéder à l'outil
 * @param visible     indique si l'outil doit être affiché sur le profil public du collaborateur
 * @param position    position initiale de l'outil dans l'ordre d'affichage du collaborateur
 */
public record PersonalToolCreateRequest(

        @NotBlank
        String name,

        String description,

        @NotBlank
        String url,

        Boolean visible,

        @Min(0)
        Integer position
) {
}