package fr.alltech.eca.mapper.collaborator;

import fr.alltech.eca.dto.collaborator.directory.CollaboratorDirectoryResponse;
import fr.alltech.eca.dto.collaborator.profile.CollaboratorPersonalProfileResponse;
import fr.alltech.eca.dto.collaborator.profile.CollaboratorPublicProfileResponse;
import fr.alltech.eca.dto.collaborator.profile.TagResponse;
import fr.alltech.eca.dto.collaborator.tool.CollaboratorToolResponse;
import fr.alltech.eca.model.collaborator.Collaborator;
import fr.alltech.eca.model.collaborator.Tag;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Assure la conversion des modèles de collaborateur en DTO destinés aux réponses de l'API.
 */
@Component
public class CollaboratorMapper {

    /**
     * Convertit un collaborateur en DTO représentant son profil personnel.
     *
     * @param collaborator collaborateur dont le profil doit être converti
     * @param tools        liste fusionnée des outils officiels et personnels du collaborateur
     * @return DTO contenant les informations complètes du profil personnel
     */
    public CollaboratorPersonalProfileResponse toPersonalProfileResponse(
            Collaborator collaborator,
            List<CollaboratorToolResponse> tools
    ) {
        return new CollaboratorPersonalProfileResponse(
                collaborator.getAdIdentifier(),
                collaborator.getFirstName(),
                collaborator.getLastName(),
                collaborator.getEmail(),
                collaborator.getAgencyCode(),
                collaborator.getPresentation(),
                collaborator.getPhotoUrl(),
                collaborator.isOnboardingCompleted(),

                // Convertit les tags du collaborateur en DTO de réponse.
                collaborator.getTags().stream()
                        .map(tag -> new TagResponse(
                                tag.getType(),
                                tag.getValue()
                        ))
                        .toList(),

                // Fournit une copie non modifiable de la liste des outils.
                List.copyOf(tools)
        );
    }

    /**
     * Convertit un collaborateur en DTO représentant son profil public.
     *
     * @param collaborator collaborateur dont le profil doit être converti
     * @param tools        liste des outils officiels et personnels visibles sur le profil public
     * @return DTO contenant les informations publiques du collaborateur
     */
    public CollaboratorPublicProfileResponse toPublicProfileResponse(
            Collaborator collaborator,
            List<CollaboratorToolResponse> tools
    ) {
        return new CollaboratorPublicProfileResponse(
                collaborator.getAdIdentifier(),
                collaborator.getFirstName(),
                collaborator.getLastName(),
                collaborator.getAgencyCode(),
                collaborator.getPresentation(),
                collaborator.getPhotoUrl(),
                collaborator.getTags().stream()
                        .map(tag -> new TagResponse(tag.getType(), tag.getValue()))
                        .toList(),
                List.copyOf(tools)
        );
    }

    /**
     * Convertit un collaborateur en DTO destiné à l'affichage dans l'annuaire.
     * <p>
     * Extrait séparément les professions et les sujets sur lesquels le collaborateur
     * accepte d'être sollicité à partir des tags associés à son profil.
     *
     * @param collaborator collaborateur dont les informations doivent être converties
     * @return DTO contenant les informations du collaborateur affichées dans l'annuaire
     */
    public CollaboratorDirectoryResponse toDirectoryResponse(
            Collaborator collaborator
    ) {
        // Extrait les valeurs des tags de type "profession".
        List<String> professions = collaborator.getTags().stream()
                .filter(tag -> "profession".equalsIgnoreCase(tag.getType()))
                .map(Tag::getValue)
                .toList();

        // Extrait les valeurs des tags de type "SOLICITABLE".
        List<String> solicitableTags = collaborator.getTags().stream()
                .filter(tag -> "SOLICITABLE".equalsIgnoreCase(tag.getType()))
                .map(Tag::getValue)
                .toList();

        return new CollaboratorDirectoryResponse(
                collaborator.getAdIdentifier(),
                collaborator.getFirstName(),
                collaborator.getLastName(),
                collaborator.getAgencyCode(),
                professions,
                collaborator.getPhotoUrl(),
                collaborator.getPresentation(),
                solicitableTags
        );
    }
}