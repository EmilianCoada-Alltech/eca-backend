package fr.alltech.eca.mapper.collaborator;

import fr.alltech.eca.dto.collaborator.CollaboratorProfileResponse;
import fr.alltech.eca.dto.collaborator.PersonalToolResponse;
import fr.alltech.eca.dto.collaborator.TagResponse;
import fr.alltech.eca.dto.collaborator.ToolPreferenceResponse;
import fr.alltech.eca.model.collaborator.Collaborator;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CollaboratorMapper {

    public CollaboratorProfileResponse toProfileResponse(
            Collaborator collaborator
    ) {
        return new CollaboratorProfileResponse(
                collaborator.getAdIdentifier(),
                collaborator.getFirstName(),
                collaborator.getLastName(),
                collaborator.getEmail(),
                collaborator.getAgencyCode(),
                collaborator.getPresentation(),
                collaborator.getPhotoUrl(),
                collaborator.isOnboardingCompleted(),

                List.copyOf(
                        collaborator.getTags().stream()
                                .map(tag -> new TagResponse(
                                        tag.getType(),
                                        tag.getValue()
                                ))
                                .toList()
                ),

                collaborator.getToolPreferences().stream()
                        .map(preference -> new ToolPreferenceResponse(
                                preference.getToolId(),
                                preference.isVisible(),
                                preference.getPosition()
                        ))
                        .toList(),

                collaborator.getPersonalTools().stream()
                        .map(tool -> new PersonalToolResponse(
                                tool.getName(),
                                tool.getDescription(),
                                tool.getUrl(),
                                tool.isVisible(),
                                tool.getPosition()
                        ))
                        .toList()
        );
    }
}