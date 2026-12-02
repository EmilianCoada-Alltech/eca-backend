package fr.alltech.eca.dto.collaborator.tool;

/**
 * Représente un outil associé au profil d'un collaborateur,
 * qu'il soit issu du catalogue officiel ou ajouté à titre personnel.
 *
 * @param type        type d'outil (OFFICIAL ou PERSONAL)
 * @param toolId      identifiant de l'outil dans le catalogue ou dans le profil du collaborateur
 * @param name        nom de l'outil
 * @param description description de l'outil
 * @param url         URL permettant d'accéder à l'outil
 * @param visible     indique si l'outil est affiché sur le profil public du collaborateur
 * @param position    position de l'outil dans l'ordre d'affichage défini par le collaborateur
 */
public record CollaboratorToolResponse(
        String type,
        String toolId,
        String name,
        String description,
        String url,
        boolean visible,
        int position
) {
}