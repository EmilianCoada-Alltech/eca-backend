package fr.alltech.eca.service.collaborator;

import fr.alltech.eca.dto.collaborator.directory.CollaboratorDirectoryResponse;
import fr.alltech.eca.dto.collaborator.profile.CollaboratorPersonalProfileResponse;
import fr.alltech.eca.dto.collaborator.profile.CollaboratorProfileUpdateRequest;
import fr.alltech.eca.dto.collaborator.profile.CollaboratorPublicProfileResponse;
import fr.alltech.eca.dto.collaborator.profile.TagUpdateRequest;
import fr.alltech.eca.dto.collaborator.tool.CollaboratorToolResponse;
import fr.alltech.eca.dto.collaborator.tool.PersonalToolUpdateRequest;
import fr.alltech.eca.dto.collaborator.tool.ToolPreferenceUpdateRequest;
import fr.alltech.eca.dto.tool.PersonalToolCreateRequest;
import fr.alltech.eca.exception.CollaboratorNotFoundException;
import fr.alltech.eca.mapper.collaborator.CollaboratorMapper;
import fr.alltech.eca.model.collaborator.Collaborator;
import fr.alltech.eca.model.collaborator.PersonalTool;
import fr.alltech.eca.model.collaborator.Tag;
import fr.alltech.eca.model.collaborator.ToolPreference;
import fr.alltech.eca.model.tool.Tool;
import fr.alltech.eca.repository.collaborator.CollaboratorRepository;
import fr.alltech.eca.repository.tool.ToolRepository;
import org.springframework.stereotype.Service;

import java.util.*;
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

    public CollaboratorPersonalProfileResponse getCollaboratorPersonalProfile(String adIdentifier) {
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
                                tool.getId(),
                                tool.getName(),
                                tool.getDescription(),
                                tool.getUrl(),
                                tool.isVisible(),
                                tool.getPosition()
                        ))
                        .toList();

        List<CollaboratorToolResponse> mergedTools =
                java.util.stream.Stream.concat(tools.stream(), personalTools.stream())
                        .sorted(Comparator.comparingInt(CollaboratorToolResponse::position))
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
                                tool.getId(),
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

    public CollaboratorPersonalProfileResponse updateMyProfile(
            String adIdentifier,
            CollaboratorProfileUpdateRequest request
    ) {
        Collaborator collaborator = getCollaboratorById(adIdentifier);

        if (request.presentation() != null) {
            collaborator.setPresentation(
                    request.presentation().isNull()
                            ? null
                            : request.presentation().asText()
            );
        }

        if (request.photoUrl() != null) {
            collaborator.setPhotoUrl(
                    request.photoUrl().isNull()
                            ? null
                            : request.photoUrl().asText()
            );
        }

        if (request.addTags() != null) {
            request.addTags().stream()
                    .map(this::toTag)
                    .filter(tag -> collaborator.getTags().stream()
                            .noneMatch(existing -> tagsMatch(existing, tag)))
                    .forEach(collaborator.getTags()::add);
        }

        if (request.removeTags() != null) {
            request.removeTags().stream()
                    .map(this::toTag)
                    .forEach(tag -> collaborator.getTags().removeIf(
                            existing -> tagsMatch(existing, tag)
                    ));
        }

        Collaborator savedCollaborator = collaboratorRepository.save(collaborator);

        return getCollaboratorPersonalProfile(savedCollaborator.getAdIdentifier());
    }

    private Tag toTag(TagUpdateRequest request) {
        return new Tag(request.type().trim(), request.value().trim());
    }

    private boolean tagsMatch(Tag first, Tag second) {
        return first.getType().equalsIgnoreCase(second.getType())
                && first.getValue().equalsIgnoreCase(second.getValue());
    }

    public CollaboratorToolResponse addPersonalTool(
            String adIdentifier,
            PersonalToolCreateRequest request
    ) {
        Collaborator collaborator = getCollaboratorById(adIdentifier);

        PersonalTool personalTool = new PersonalTool();
        personalTool.setName(request.name().trim());
        personalTool.setDescription(request.description());
        personalTool.setUrl(request.url().trim());
        personalTool.setVisible(request.visible() == null || request.visible());
        personalTool.setPosition(request.position() == null ? 0 : request.position());

        if (collaborator.getPersonalTools() == null) {
            collaborator.setPersonalTools(new java.util.ArrayList<>());
        }

        collaborator.getPersonalTools().add(personalTool);

        collaboratorRepository.save(collaborator);

        return new CollaboratorToolResponse(
                "PERSONAL",
                personalTool.getId(),
                personalTool.getName(),
                personalTool.getDescription(),
                personalTool.getUrl(),
                personalTool.isVisible(),
                personalTool.getPosition()
        );
    }


    public CollaboratorToolResponse updatePersonalTool(
            String adIdentifier,
            String toolId,
            PersonalToolUpdateRequest request
    ) {
        Collaborator collaborator = getCollaboratorById(adIdentifier);

        PersonalTool personalTool = collaborator.getPersonalTools().stream()
                .filter(tool -> tool.getId().equals(toolId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Personal tool not found: " + toolId
                ));

        if (request.name() != null) {
            String name = request.name().isNull()
                    ? null
                    : request.name().asString();

            if (name == null || name.isBlank()) {
                throw new IllegalArgumentException("Personal tool name cannot be blank");
            }

            personalTool.setName(name.trim());
        }

        if (request.description() != null) {
            personalTool.setDescription(
                    request.description().isNull()
                            ? null
                            : request.description().asString()
            );
        }

        if (request.url() != null) {
            String url = request.url().isNull()
                    ? null
                    : request.url().asString();

            if (url == null || url.isBlank()) {
                throw new IllegalArgumentException("Personal tool URL cannot be blank");
            }

            personalTool.setUrl(url.trim());
        }

        if (request.visible() != null) {
            if (request.visible().isNull()) {
                throw new IllegalArgumentException("Visibility cannot be null");
            }

            personalTool.setVisible(request.visible().booleanValue());
        }

        if (request.position() != null) {
            if (request.position().isNull()) {
                throw new IllegalArgumentException("Position cannot be null");
            }

            int position = request.position().intValue();

            if (position < 0) {
                throw new IllegalArgumentException(
                        "Position must be greater than or equal to zero"
                );
            }

            personalTool.setPosition(position);
        }

        collaboratorRepository.save(collaborator);

        return new CollaboratorToolResponse(
                "PERSONAL",
                personalTool.getId(),
                personalTool.getName(),
                personalTool.getDescription(),
                personalTool.getUrl(),
                personalTool.isVisible(),
                personalTool.getPosition()
        );
    }


    public void deletePersonalTool(String adIdentifier, String toolId) {
        Collaborator collaborator = getCollaboratorById(adIdentifier);

        boolean removed = collaborator.getPersonalTools()
                .removeIf(tool -> tool.getId().equals(toolId));

        if (!removed) {
            throw new IllegalArgumentException(
                    "Personal tool not found: " + toolId
            );
        }

        collaboratorRepository.save(collaborator);
    }

    public void updateToolPreferences(
            String adIdentifier,
            List<ToolPreferenceUpdateRequest> requests
    ) {
        Collaborator collaborator = getCollaboratorById(adIdentifier);

        Set<String> toolIds = new HashSet<>();

        for (ToolPreferenceUpdateRequest request : requests) {
            if (!toolIds.add(request.toolId())) {
                throw new IllegalArgumentException(
                        "Duplicate tool preference: " + request.toolId()
                );
            }
        }

        List<String> officialToolIds = toolRepository.findAll().stream()
                .map(Tool::getId)
                .toList();

        for (String toolId : toolIds) {
            if (!officialToolIds.contains(toolId)) {
                throw new IllegalArgumentException(
                        "Official tool not found: " + toolId
                );
            }
        }

        List<ToolPreference> preferences = requests.stream()
                .map(request -> new ToolPreference(
                        request.toolId(),
                        request.visible(),
                        request.position()
                ))
                .toList();

        collaborator.setToolPreferences(new ArrayList<>(preferences));

        collaboratorRepository.save(collaborator);
    }
}