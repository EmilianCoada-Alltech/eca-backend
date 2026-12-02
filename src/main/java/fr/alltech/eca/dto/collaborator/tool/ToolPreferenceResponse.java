package fr.alltech.eca.dto.collaborator.tool;

/**
 * Représente les préférences d'affichage d'un outil officiel pour un collaborateur.
 *
 * @param toolId   identifiant de l'outil dans le catalogue officiel
 * @param visible  indique si l'outil doit être affiché sur le profil public du collaborateur
 * @param position position de l'outil dans l'ordre d'affichage défini par le collaborateur
 */
public record ToolPreferenceResponse(
        String toolId,
        boolean visible,
        int position
) {
}