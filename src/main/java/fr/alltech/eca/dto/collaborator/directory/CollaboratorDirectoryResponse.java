package fr.alltech.eca.dto.collaborator.directory;

import java.util.List;

/**
 * Représente les informations d'un collaborateur affichées dans l'annuaire.
 *
 * @param adIdentifier    identifiant AD du collaborateur
 * @param firstName       prénom du collaborateur
 * @param lastName        nom de famille du collaborateur
 * @param agencyCode      code de l'agence à laquelle le collaborateur est rattaché
 * @param professions     liste des professions du collaborateur
 * @param photoUrl        URL de la photo de profil du collaborateur
 * @param presentation    présentation personnelle du collaborateur
 * @param solicitableTags liste des tags indiquant les sujets sur lesquels le collaborateur peut être sollicité
 */
public record CollaboratorDirectoryResponse(
        String adIdentifier,
        String firstName,
        String lastName,
        String agencyCode,
        List<String> professions,
        String photoUrl,
        String presentation,
        List<String> solicitableTags
) {
}