package fr.alltech.eca.dto.collaborator.profile;

import tools.jackson.databind.JsonNode;

import java.util.List;

/**
 * Représente les données transmises pour modifier le profil personnel d'un collaborateur.
 * <p>
 * Les champs de type JsonNode permettent de distinguer une propriété absente
 * d'une propriété explicitement définie à null dans la requête JSON.
 *
 * @param presentation nouvelle présentation du collaborateur, ou null pour effacer la valeur existante
 * @param photoUrl     nouvelle URL de la photo de profil, ou null pour effacer la valeur existante
 * @param addTags      liste des tags à ajouter au profil
 * @param removeTags   liste des tags à retirer du profil
 */
public record CollaboratorProfileUpdateRequest(
        JsonNode presentation,
        JsonNode photoUrl,
        List<TagUpdateRequest> addTags,
        List<TagUpdateRequest> removeTags
) {
}