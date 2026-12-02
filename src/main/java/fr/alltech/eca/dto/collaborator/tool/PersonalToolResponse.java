package fr.alltech.eca.dto.collaborator.tool;

/**
 * Représente les informations d'un outil personnel ajouté par un collaborateur.
 *
 * @param name        nom de l'outil personnel
 * @param description description de l'outil
 * @param url         URL permettant d'accéder à l'outil
 * @param visible     indique si l'outil est affiché sur le profil public du collaborateur
 * @param position    position de l'outil dans l'ordre d'affichage défini par le collaborateur
 */
public record PersonalToolResponse(
        String name,
        String description,
        String url,
        boolean visible,
        int position
) {
}