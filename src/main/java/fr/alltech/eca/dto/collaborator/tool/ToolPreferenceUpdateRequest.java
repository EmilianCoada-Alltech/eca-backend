package fr.alltech.eca.dto.collaborator.tool;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Représente les préférences d'affichage à appliquer à un outil officiel
 * pour un collaborateur.
 *
 * @param toolId   identifiant de l'outil dans le catalogue officiel
 * @param visible  indique si l'outil doit être affiché sur le profil public du collaborateur
 * @param position position de l'outil dans l'ordre d'affichage défini par le collaborateur
 */
public record ToolPreferenceUpdateRequest(
        @NotBlank String toolId,

        @NotNull Boolean visible,

        @NotNull @Min(0) Integer position
) {
}