package fr.alltech.eca.dto.collaborator.profile;

import fr.alltech.eca.dto.collaborator.tool.CollaboratorToolResponse;

import java.util.List;

/**
 * Représente le profil personnel complet d'un collaborateur.
 *
 * @param adIdentifier        identifiant AD du collaborateur
 * @param firstName           prénom du collaborateur
 * @param lastName            nom de famille du collaborateur
 * @param email               adresse e-mail professionnelle du collaborateur
 * @param agencyCode          code de l'agence à laquelle le collaborateur est rattaché
 * @param presentation        présentation personnelle du collaborateur
 * @param photoUrl            URL de la photo de profil du collaborateur
 * @param onboardingCompleted indique si le collaborateur a terminé son parcours d'intégration
 * @param tags                liste des tags associés au profil du collaborateur
 * @param tools               liste fusionnée des outils officiels et personnels du collaborateur, avec leurs préférences d'affichage
 */
public record CollaboratorPersonalProfileResponse(
        String adIdentifier,
        String firstName,
        String lastName,
        String email,
        String agencyCode,
        String presentation,
        String photoUrl,
        boolean onboardingCompleted,
        List<TagResponse> tags,
        List<CollaboratorToolResponse> tools
) {
}