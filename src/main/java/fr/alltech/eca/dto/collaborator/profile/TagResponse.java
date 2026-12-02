package fr.alltech.eca.dto.collaborator.profile;

/**
 * Représente un tag associé au profil d'un collaborateur.
 *
 * @param type  catégorie du tag (par exemple : profession, client, mission ou sujet de sollicitation)
 * @param value valeur du tag
 */
public record TagResponse(
        String type,
        String value
) {
}