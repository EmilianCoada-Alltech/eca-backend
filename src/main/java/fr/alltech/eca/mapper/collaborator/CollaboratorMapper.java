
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

@Component
public class CollaboratorMapper {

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

                collaborator.getTags().stream()
                        .map(tag -> new TagResponse(
                                tag.getType(),
                                tag.getValue()
                        ))
                        .toList(),

                List.copyOf(tools)
        );
    }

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

    public CollaboratorDirectoryResponse toDirectoryResponse(
            Collaborator collaborator
    ) {
        List<String> professions = collaborator.getTags().stream()
                .filter(tag -> "profession".equalsIgnoreCase(tag.getType()))
                .map(Tag::getValue)
                .toList();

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
