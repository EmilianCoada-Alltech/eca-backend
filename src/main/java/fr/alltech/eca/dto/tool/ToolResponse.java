package fr.alltech.eca.dto.tool;

/**
 * Représente les informations d'un outil officiel du catalogue ECA.
 *
 * @param id          identifiant unique de l'outil
 * @param name        nom de l'outil
 * @param description description de l'outil
 * @param url         URL permettant d'accéder à l'outil
 */
public record ToolResponse(
        String id,
        String name,
        String description,
        String url
) {
}