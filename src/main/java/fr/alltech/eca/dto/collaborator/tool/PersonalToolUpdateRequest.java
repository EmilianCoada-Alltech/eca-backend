package fr.alltech.eca.dto.collaborator.tool;

import tools.jackson.databind.JsonNode;

/**
 * Représente les données transmises pour modifier un outil personnel.
 * <p>
 * Les champs de type JsonNode permettent de distinguer une propriété absente
 * d'une propriété explicitement définie à null dans la requête JSON.
 *
 * @param name        nouveau nom de l'outil
 * @param description nouvelle description de l'outil, ou null pour effacer la valeur existante
 * @param url         nouvelle URL de l'outil
 * @param visible     indique si l'outil doit être affiché sur le profil public
 * @param position    nouvelle position de l'outil dans l'ordre d'affichage
 */
public record PersonalToolUpdateRequest(
        JsonNode name,

        JsonNode description,

        JsonNode url,

        JsonNode visible,

        JsonNode position
) {
}