
package fr.alltech.eca.mapper.collaborator;

import fr.alltech.eca.dto.collaborator.CollaboratorPersonalProfileResponse;
import fr.alltech.eca.dto.collaborator.CollaboratorPublicProfileResponse;
import fr.alltech.eca.dto.collaborator.CollaboratorToolResponse;
import fr.alltech.eca.dto.collaborator.TagResponse;
import fr.alltech.eca.model.collaborator.Collaborator;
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
}
