package fr.alltech.eca.service.collaborator;

import fr.alltech.eca.dto.collaborator.CollaboratorDirectoryResponse;
import fr.alltech.eca.dto.collaborator.CollaboratorPersonalProfileResponse;
import fr.alltech.eca.dto.collaborator.CollaboratorPublicProfileResponse;
import fr.alltech.eca.dto.collaborator.CollaboratorToolResponse;
import fr.alltech.eca.exception.CollaboratorNotFoundException;
import fr.alltech.eca.mapper.collaborator.CollaboratorMapper;
import fr.alltech.eca.model.collaborator.Collaborator;
import fr.alltech.eca.model.collaborator.PersonalTool;
import fr.alltech.eca.model.collaborator.ToolPreference;
import fr.alltech.eca.model.tool.Tool;
import fr.alltech.eca.repository.collaborator.CollaboratorRepository;
import fr.alltech.eca.repository.tool.ToolRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class CollaboratorService {

    private final CollaboratorRepository collaboratorRepository;
    private final ToolRepository toolRepository;
    private final CollaboratorMapper collaboratorMapper;

    public CollaboratorService(
            CollaboratorRepository collaboratorRepository,
            ToolRepository toolRepository,
            CollaboratorMapper collaboratorMapper
    ) {
        this.collaboratorRepository = collaboratorRepository;
        this.toolRepository = toolRepository;
        this.collaboratorMapper = collaboratorMapper;
    }

    public Collaborator getCollaboratorById(String adIdentifier) {
        return collaboratorRepository.findById(adIdentifier)
                .orElseThrow(() -> new CollaboratorNotFoundException(adIdentifier));
    }

    public CollaboratorPersonalProfileResponse getCollaboratorProfile(String adIdentifier) {
        Collaborator collaborator = getCollaboratorById(adIdentifier);

        List<Tool> officialTools = toolRepository.findAll();

        Map<String, ToolPreference> preferencesByToolId =
                collaborator.getToolPreferences().stream()
                        .collect(Collectors.toMap(
                                ToolPreference::getToolId,
                                Function.identity()
                        ));

        List<CollaboratorToolResponse> tools = officialTools.stream()
                .map(tool -> {
                    ToolPreference preference = preferencesByToolId.get(tool.getId());

                    boolean visible = preference == null || preference.isVisible();
                    int position = preference == null ? 0 : preference.getPosition();

                    return new CollaboratorToolResponse(
                            "OFFICIAL",
                            tool.getId(),
                            tool.getName(),
                            tool.getDescription(),
                            tool.getUrl(),
                            visible,
                            position
                    );
                })
                .toList();

        List<CollaboratorToolResponse> personalTools =
                collaborator.getPersonalTools().stream()
                        .map(tool -> new CollaboratorToolResponse(
                                "PERSONAL",
                                null,
                                tool.getName(),
                                tool.getDescription(),
                                tool.getUrl(),
                                tool.isVisible(),
                                tool.getPosition()
                        ))
                        .toList();

        List<CollaboratorToolResponse> mergedTools =
                java.util.stream.Stream.concat(tools.stream(), personalTools.stream())
                        .toList();

        return collaboratorMapper.toPersonalProfileResponse(collaborator, mergedTools);
    }

    public CollaboratorPublicProfileResponse getCollaboratorPublicProfile(String adIdentifier) {
        Collaborator collaborator = getCollaboratorById(adIdentifier);

        List<Tool> officialTools = toolRepository.findAll();

        Map<String, ToolPreference> preferencesByToolId =
                collaborator.getToolPreferences().stream()
                        .collect(Collectors.toMap(
                                ToolPreference::getToolId,
                                Function.identity()
                        ));

        List<CollaboratorToolResponse> officialToolResponses = officialTools.stream()
                .map(tool -> {
                    ToolPreference preference = preferencesByToolId.get(tool.getId());

                    boolean visible = preference == null || preference.isVisible();
                    int position = preference == null ? 0 : preference.getPosition();

                    return new CollaboratorToolResponse(
                            "OFFICIAL",
                            tool.getId(),
                            tool.getName(),
                            tool.getDescription(),
                            tool.getUrl(),
                            visible,
                            position
                    );
                })
                .filter(CollaboratorToolResponse::visible)
                .toList();

        List<CollaboratorToolResponse> personalToolResponses =
                collaborator.getPersonalTools().stream()
                        .filter(PersonalTool::isVisible)
                        .map(tool -> new CollaboratorToolResponse(
                                "PERSONAL",
                                null,
                                tool.getName(),
                                tool.getDescription(),
                                tool.getUrl(),
                                tool.isVisible(),
                                tool.getPosition()
                        ))
                        .toList();

        List<CollaboratorToolResponse> visibleTools =
                java.util.stream.Stream.concat(
                        officialToolResponses.stream(),
                        personalToolResponses.stream()
                ).toList();

        return collaboratorMapper.toPublicProfileResponse(collaborator, visibleTools);
    }

    public List<CollaboratorDirectoryResponse> searchCollaborators(String query) {
        return collaboratorRepository.search(query).stream()
                .map(collaboratorMapper::toDirectoryResponse)
                .toList();
    }
}