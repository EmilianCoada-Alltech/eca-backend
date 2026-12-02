package fr.alltech.eca.dto.collaborator.profile;

import fr.alltech.eca.dto.collaborator.tool.CollaboratorToolResponse;

import java.util.List;

/**
 * Représente les informations du profil public d'un collaborateur.
 *
 * @param adIdentifier identifiant AD du collaborateur
 * @param firstName    prénom du collaborateur
 * @param lastName     nom de famille du collaborateur
 * @param agencyCode   code de l'agence à laquelle le collaborateur est rattaché
 * @param presentation présentation personnelle du collaborateur
 * @param photoUrl     URL de la photo de profil du collaborateur
 * @param tags         liste des tags publics associés au profil du collaborateur
 * @param tools        liste des outils personnels et officiels visibles sur le profil public
 */
public record CollaboratorPublicProfileResponse(
        String adIdentifier,
        String firstName,
        String lastName,
        String agencyCode,
        String presentation,
        String photoUrl,
        List<TagResponse> tags,
        List<CollaboratorToolResponse> tools
) {
}