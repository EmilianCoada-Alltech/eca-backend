package fr.alltech.eca.dto.collaborator.profile;

import jakarta.validation.constraints.NotBlank;

/**
 * Représente un tag à ajouter ou à retirer du profil d'un collaborateur.
 *
 * @param type  catégorie du tag (par exemple : profession, client, mission ou sujet de sollicitation)
 * @param value valeur du tag
 */
public record TagUpdateRequest(
        @NotBlank String type,
        @NotBlank String value
) {
}