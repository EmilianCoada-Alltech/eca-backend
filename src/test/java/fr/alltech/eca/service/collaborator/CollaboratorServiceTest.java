package fr.alltech.eca.service.collaborator;

import fr.alltech.eca.dto.collaborator.directory.CollaboratorDirectoryResponse;
import fr.alltech.eca.dto.collaborator.profile.CollaboratorPersonalProfileResponse;
import fr.alltech.eca.dto.collaborator.profile.CollaboratorProfileUpdateRequest;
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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.openapitools.jackson.nullable.JsonNullable;
import tools.jackson.databind.node.JsonNodeFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CollaboratorServiceTest {

    @Mock
    private CollaboratorRepository collaboratorRepository;

    @Mock
    private ToolRepository toolRepository;

    @Mock
    private CollaboratorMapper collaboratorMapper;

    @InjectMocks
    private CollaboratorService collaboratorService;

    @Test
    void shouldReturnCollaboratorWhenFound() {
        String adIdentifier = "user123";

        Collaborator collaborator = new Collaborator(
                adIdentifier,
                "John",
                "Doe",
                "john.doe@alltech.fr",
                "NIORT"
        );

        when(collaboratorRepository.findById(adIdentifier))
                .thenReturn(Optional.of(collaborator));

        Collaborator result =
                collaboratorService.getCollaboratorById(adIdentifier);

        assertNotNull(result);
        assertEquals(adIdentifier, result.getAdIdentifier());
        assertEquals("John", result.getFirstName());

        verify(collaboratorRepository).findById(adIdentifier);
        verifyNoInteractions(toolRepository, collaboratorMapper);
    }

    @Test
    void shouldThrowExceptionWhenCollaboratorNotFound() {
        String adIdentifier = "unknown";

        when(collaboratorRepository.findById(adIdentifier))
                .thenReturn(Optional.empty());

        assertThrows(
                CollaboratorNotFoundException.class,
                () -> collaboratorService.getCollaboratorById(adIdentifier)
        );

        verify(collaboratorRepository).findById(adIdentifier);
        verifyNoInteractions(toolRepository, collaboratorMapper);
    }

    @Test
    void shouldReturnCollaboratorProfileWhenFound() {
        String adIdentifier = "user123";

        Collaborator collaborator = new Collaborator(
                adIdentifier,
                "John",
                "Doe",
                "john.doe@alltech.fr",
                "NIORT"
        );

        Tool teams = new Tool(
                "teams",
                "Microsoft Teams",
                "Communication platform",
                "https://teams.microsoft.com"
        );

        List<Tool> officialTools = List.of(teams);

        List<CollaboratorToolResponse> expectedTools = List.of(
                new CollaboratorToolResponse(
                        "OFFICIAL",
                        "teams",
                        "Microsoft Teams",
                        "Communication platform",
                        "https://teams.microsoft.com",
                        true,
                        0
                )
        );

        CollaboratorPersonalProfileResponse expectedResponse =
                new CollaboratorPersonalProfileResponse(
                        adIdentifier,
                        "John",
                        "Doe",
                        "john.doe@alltech.fr",
                        "NIORT",
                        null,
                        null,
                        false,
                        List.of(),
                        expectedTools
                );

        when(collaboratorRepository.findById(adIdentifier))
                .thenReturn(Optional.of(collaborator));

        when(toolRepository.findAll())
                .thenReturn(officialTools);

        when(collaboratorMapper.toPersonalProfileResponse(collaborator, expectedTools))
                .thenReturn(expectedResponse);

        CollaboratorPersonalProfileResponse result =
                collaboratorService.getCollaboratorPersonalProfile(adIdentifier);

        assertNotNull(result);
        assertEquals(expectedResponse, result);

        assertEquals(1, result.tools().size());
        assertEquals("teams", result.tools().get(0).toolId());
        assertTrue(result.tools().get(0).visible());
        assertEquals(0, result.tools().get(0).position());

        verify(collaboratorRepository).findById(adIdentifier);
        verify(toolRepository).findAll();
        verify(collaboratorMapper).toPersonalProfileResponse(collaborator, expectedTools);
    }

    @Test
    void shouldThrowExceptionWhenProfileCollaboratorNotFound() {
        String adIdentifier = "unknown";

        when(collaboratorRepository.findById(adIdentifier))
                .thenReturn(Optional.empty());

        assertThrows(
                CollaboratorNotFoundException.class,
                () -> collaboratorService.getCollaboratorPersonalProfile(adIdentifier)
        );

        verify(collaboratorRepository).findById(adIdentifier);
        verifyNoInteractions(toolRepository, collaboratorMapper);
    }

    @Test
    void shouldApplyExistingToolPreferences() {
        String adIdentifier = "user123";

        Collaborator collaborator = new Collaborator(
                adIdentifier, "John", "Doe",
                "john.doe@alltech.fr", "NIORT"
        );

        collaborator.setToolPreferences(List.of(
                new ToolPreference("teams", false, 3)
        ));

        Tool teams = new Tool(
                "teams", "Microsoft Teams",
                "Communication platform", "https://teams.microsoft.com"
        );

        Tool moocit = new Tool(
                "moocit", "MOOCit",
                "Learning platform", "https://moocit.example.com"
        );

        when(collaboratorRepository.findById(adIdentifier))
                .thenReturn(Optional.of(collaborator));

        when(toolRepository.findAll())
                .thenReturn(List.of(teams, moocit));

        doAnswer(invocation -> {
            List<CollaboratorToolResponse> tools = invocation.getArgument(1);

            assertEquals(2, tools.size());

// MOOCit: default visible tool, position 0
            CollaboratorToolResponse moocitResponse = tools.get(0);
            assertEquals("moocit", moocitResponse.toolId());
            assertTrue(moocitResponse.visible());
            assertEquals(0, moocitResponse.position());

// Teams: hidden by preference, position 3
            CollaboratorToolResponse teamsResponse = tools.get(1);
            assertEquals("teams", teamsResponse.toolId());
            assertFalse(teamsResponse.visible());
            assertEquals(3, teamsResponse.position());

            return null;
        }).when(collaboratorMapper)
                .toPersonalProfileResponse(eq(collaborator), anyList());

        collaboratorService.getCollaboratorPersonalProfile(adIdentifier);

        verify(collaboratorMapper).toPersonalProfileResponse(eq(collaborator), anyList());
    }

    @Test
    void shouldIncludePersonalToolsInMergedResponse() {
        String adIdentifier = "user123";

        Collaborator collaborator = new Collaborator(
                adIdentifier, "John", "Doe",
                "john.doe@alltech.fr", "NIORT"
        );

        collaborator.setPersonalTools(List.of(
                new PersonalTool(
                        "1",
                        "My Tool",
                        "Personal development tool",
                        "https://example.com/tool",
                        true,
                        2
                )
        ));

        when(collaboratorRepository.findById(adIdentifier))
                .thenReturn(Optional.of(collaborator));

        when(toolRepository.findAll()).thenReturn(List.of());

        doAnswer(invocation -> {
            List<CollaboratorToolResponse> tools = invocation.getArgument(1);

            assertEquals(1, tools.size());

            CollaboratorToolResponse personalTool = tools.get(0);

            assertEquals("PERSONAL", personalTool.type());
            assertEquals("1", personalTool.toolId());
            assertEquals("My Tool", personalTool.name());
            assertEquals("Personal development tool", personalTool.description());
            assertEquals("https://example.com/tool", personalTool.url());
            assertTrue(personalTool.visible());
            assertEquals(2, personalTool.position());

            return null;
        }).when(collaboratorMapper)
                .toPersonalProfileResponse(eq(collaborator), anyList());

        collaboratorService.getCollaboratorPersonalProfile(adIdentifier);

        verify(collaboratorMapper).toPersonalProfileResponse(eq(collaborator), anyList());
    }

    @Test
    void shouldIgnorePreferencesForToolsMissingFromCatalogue() {
        String adIdentifier = "user123";

        Collaborator collaborator = new Collaborator(
                adIdentifier, "John", "Doe",
                "john.doe@alltech.fr", "NIORT"
        );

        collaborator.setToolPreferences(List.of(
                new ToolPreference("deleted-tool", true, 1)
        ));

        Tool teams = new Tool(
                "teams", "Microsoft Teams",
                "Communication platform", "https://teams.microsoft.com"
        );

        when(collaboratorRepository.findById(adIdentifier))
                .thenReturn(Optional.of(collaborator));

        when(toolRepository.findAll()).thenReturn(List.of(teams));

        doAnswer(invocation -> {
            List<CollaboratorToolResponse> tools = invocation.getArgument(1);

            assertEquals(1, tools.size());
            assertEquals("teams", tools.get(0).toolId());

            assertFalse(tools.stream()
                    .anyMatch(tool -> "deleted-tool".equals(tool.toolId())));

            return null;
        }).when(collaboratorMapper)
                .toPersonalProfileResponse(eq(collaborator), anyList());

        collaboratorService.getCollaboratorPersonalProfile(adIdentifier);

        verify(collaboratorMapper).toPersonalProfileResponse(eq(collaborator), anyList());
    }

    @Test
    void shouldReturnPublicProfileWithOnlyVisibleOfficialTools() {
        String adIdentifier = "user123";

        Collaborator collaborator = new Collaborator();
        collaborator.setAdIdentifier(adIdentifier);
        collaborator.setToolPreferences(List.of(
                new ToolPreference("TEAMS", true, 1),
                new ToolPreference("ELEVO", false, 2)
        ));

        Tool teams = new Tool("TEAMS", "Microsoft Teams", "Collaboration", "https://teams.microsoft.com");
        Tool elevo = new Tool("ELEVO", "Elevo", "HR platform", "https://elevo.example.com");
        Tool moocit = new Tool("MOOCIT", "MOOCit", "Learning platform", "https://moocit.example.com");

        when(collaboratorRepository.findById(adIdentifier))
                .thenReturn(Optional.of(collaborator));
        when(toolRepository.findAll())
                .thenReturn(List.of(teams, elevo, moocit));

        doAnswer(invocation -> {
            List<CollaboratorToolResponse> tools = invocation.getArgument(1);

            assertEquals(2, tools.size());

            assertTrue(tools.stream().anyMatch(tool -> tool.toolId().equals("TEAMS")));
            assertTrue(tools.stream().anyMatch(tool -> tool.toolId().equals("MOOCIT")));
            assertFalse(tools.stream().anyMatch(tool -> tool.toolId().equals("ELEVO")));

            return null;
        }).when(collaboratorMapper).toPublicProfileResponse(eq(collaborator), anyList());

        collaboratorService.getCollaboratorPublicProfile(adIdentifier);

        verify(collaboratorMapper).toPublicProfileResponse(eq(collaborator), anyList());
    }

    @Test
    void shouldReturnPublicProfileWithOnlyVisiblePersonalTools() {
        String adIdentifier = "user123";

        Collaborator collaborator = new Collaborator();
        collaborator.setAdIdentifier(adIdentifier);
        collaborator.setPersonalTools(List.of(
                new PersonalTool(
                        "1",
                        "My visible tool",
                        "Visible description",
                        "https://visible.example.com",
                        true,
                        1
                ),
                new PersonalTool(
                        "2",
                        "My hidden tool",
                        "Hidden description",
                        "https://hidden.example.com",
                        false,
                        2
                )
        ));

        when(collaboratorRepository.findById(adIdentifier))
                .thenReturn(Optional.of(collaborator));
        when(toolRepository.findAll()).thenReturn(List.of());

        doAnswer(invocation -> {
            List<CollaboratorToolResponse> tools = invocation.getArgument(1);

            assertEquals(1, tools.size());

            CollaboratorToolResponse visibleTool = tools.get(0);

            assertEquals("PERSONAL", visibleTool.type());
            assertEquals("My visible tool", visibleTool.name());
            assertTrue(visibleTool.visible());
            assertEquals("1", visibleTool.toolId());

            return null;
        }).when(collaboratorMapper).toPublicProfileResponse(eq(collaborator), anyList());

        collaboratorService.getCollaboratorPublicProfile(adIdentifier);

        verify(collaboratorMapper).toPublicProfileResponse(eq(collaborator), anyList());
    }

    @Test
    void shouldThrowExceptionWhenPublicProfileCollaboratorNotFound() {
        String adIdentifier = "unknown";

        when(collaboratorRepository.findById(adIdentifier))
                .thenReturn(Optional.empty());

        assertThrows(
                CollaboratorNotFoundException.class,
                () -> collaboratorService.getCollaboratorPublicProfile(adIdentifier)
        );

        verify(collaboratorRepository).findById(adIdentifier);
        verifyNoInteractions(toolRepository);
        verifyNoInteractions(collaboratorMapper);
    }

    @Test
    void shouldReturnDirectoryResponsesWhenCollaboratorsAreFound() {
        String query = "Java NIORT";

        Collaborator collaborator = new Collaborator(
                "user123",
                "John",
                "Doe",
                "john.doe@alltech.fr",
                "NIORT"
        );

        CollaboratorDirectoryResponse expectedResponse =
                new CollaboratorDirectoryResponse(
                        "user123",
                        "John",
                        "Doe",
                        "NIORT",
                        List.of("Backend Developer"),
                        "https://example.com/photo.jpg",
                        "Java developer",
                        List.of("Java", "Spring Boot")
                );

        when(collaboratorRepository.search(query))
                .thenReturn(List.of(collaborator));

        when(collaboratorMapper.toDirectoryResponse(collaborator))
                .thenReturn(expectedResponse);

        List<CollaboratorDirectoryResponse> result =
                collaboratorService.searchCollaborators(query);

        assertEquals(1, result.size());
        assertEquals(expectedResponse, result.get(0));

        verify(collaboratorRepository).search(query);
        verify(collaboratorMapper).toDirectoryResponse(collaborator);
        verifyNoInteractions(toolRepository);
    }

    @Test
    void shouldReturnEmptyListWhenNoCollaboratorsMatch() {
        String query = "UnknownSubject";

        when(collaboratorRepository.search(query))
                .thenReturn(List.of());

        List<CollaboratorDirectoryResponse> result =
                collaboratorService.searchCollaborators(query);

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(collaboratorRepository).search(query);
        verifyNoInteractions(toolRepository, collaboratorMapper);
    }

    @Test
    void shouldPassSearchQueryUnchangedToRepository() {
        String query = "Java NIORT";

        when(collaboratorRepository.search(query))
                .thenReturn(List.of());

        collaboratorService.searchCollaborators(query);

        verify(collaboratorRepository).search("Java NIORT");
    }

    @Test
    void shouldUpdateCollaboratorProfileFields() {
        String adIdentifier = "user123";

        Collaborator collaborator = new Collaborator(
                adIdentifier, "John", "Doe",
                "john.doe@alltech.fr", "NIORT"
        );

        CollaboratorPersonalProfileResponse expectedResponse =
                mock(CollaboratorPersonalProfileResponse.class);

        CollaboratorProfileUpdateRequest request =
                new CollaboratorProfileUpdateRequest(
                        JsonNodeFactory.instance.stringNode("Updated presentation"),
                        JsonNodeFactory.instance.stringNode("https://example.com/new-photo.jpg"),
                        null,
                        null
                );

        when(collaboratorRepository.findById(adIdentifier))
                .thenReturn(Optional.of(collaborator));

        when(collaboratorRepository.save(collaborator))
                .thenReturn(collaborator);

        when(toolRepository.findAll()).thenReturn(List.of());

        when(collaboratorMapper.toPersonalProfileResponse(
                eq(collaborator), anyList()
        )).thenReturn(expectedResponse);

        CollaboratorPersonalProfileResponse result =
                collaboratorService.updateMyProfile(adIdentifier, request);

        assertEquals("Updated presentation", collaborator.getPresentation());
        assertEquals(
                "https://example.com/new-photo.jpg",
                collaborator.getPhotoUrl()
        );
        assertEquals(expectedResponse, result);

        verify(collaboratorRepository).save(collaborator);
    }

    @Test
    void shouldAddAndRemoveCollaboratorTags() {
        String adIdentifier = "user123";

        Collaborator collaborator = new Collaborator(
                adIdentifier, "John", "Doe",
                "john.doe@alltech.fr", "NIORT"
        );

        collaborator.setTags(new java.util.ArrayList<>(List.of(
                new Tag("EXPERTISE", "Java"),
                new Tag("SOLICITABLE", "Spring Boot")
        )));

        CollaboratorProfileUpdateRequest request =
                new CollaboratorProfileUpdateRequest(
                        null,
                        null,
                        List.of(
                                new TagUpdateRequest("EXPERTISE", "Python"),
                                new TagUpdateRequest("EXPERTISE", "Java")
                        ),
                        List.of(
                                new TagUpdateRequest("SOLICITABLE", "Spring Boot")
                        )
                );

        when(collaboratorRepository.findById(adIdentifier))
                .thenReturn(Optional.of(collaborator));

        when(collaboratorRepository.save(collaborator))
                .thenReturn(collaborator);

        when(toolRepository.findAll()).thenReturn(List.of());

        when(collaboratorMapper.toPersonalProfileResponse(
                eq(collaborator), anyList()
        )).thenReturn(null);

        collaboratorService.updateMyProfile(adIdentifier, request);

        assertEquals(2, collaborator.getTags().size());

        assertTrue(collaborator.getTags().stream()
                .anyMatch(tag -> tag.getValue().equals("Java")));

        assertTrue(collaborator.getTags().stream()
                .anyMatch(tag -> tag.getValue().equals("Python")));

        assertFalse(collaborator.getTags().stream()
                .anyMatch(tag -> tag.getValue().equals("Spring Boot")));

        verify(collaboratorRepository).save(collaborator);
    }

    @Test
    void shouldThrowExceptionWhenUpdatingUnknownCollaborator() {
        String adIdentifier = "unknown";

        CollaboratorProfileUpdateRequest request =
                new CollaboratorProfileUpdateRequest(
                        null,
                        null,
                        null,
                        null
                );

        when(collaboratorRepository.findById(adIdentifier))
                .thenReturn(Optional.empty());

        assertThrows(
                CollaboratorNotFoundException.class,
                () -> collaboratorService.updateMyProfile(adIdentifier, request)
        );

        verify(collaboratorRepository, never()).save(any());
        verifyNoInteractions(toolRepository, collaboratorMapper);
    }

    @Test
    void shouldAddPersonalToolToCollaborator() {
        String adIdentifier = "user123";

        Collaborator collaborator = new Collaborator(
                adIdentifier,
                "John",
                "Doe",
                "john.doe@alltech.fr",
                "NIORT"
        );
        collaborator.setPersonalTools(new ArrayList<>());

        PersonalToolCreateRequest request = new PersonalToolCreateRequest(
                "My Dashboard",
                "Personal project dashboard",
                "https://example.com/dashboard",
                true,
                3
        );

        when(collaboratorRepository.findById(adIdentifier))
                .thenReturn(Optional.of(collaborator));

        when(collaboratorRepository.save(collaborator))
                .thenReturn(collaborator);

        CollaboratorToolResponse result =
                collaboratorService.addPersonalTool(adIdentifier, request);

        assertNotNull(result);
        assertEquals("PERSONAL", result.type());
        assertNotNull(result.toolId());
        assertFalse(result.toolId().isBlank());
        assertEquals("My Dashboard", result.name());
        assertEquals("Personal project dashboard", result.description());
        assertEquals("https://example.com/dashboard", result.url());
        assertTrue(result.visible());
        assertEquals(3, result.position());

        assertEquals(1, collaborator.getPersonalTools().size());
        assertEquals(result.toolId(), collaborator.getPersonalTools().get(0).getId());

        verify(collaboratorRepository).findById(adIdentifier);
        verify(collaboratorRepository).save(collaborator);
        verifyNoInteractions(toolRepository, collaboratorMapper);
    }

    @Test
    void shouldApplyDefaultValuesWhenAddingPersonalTool() {
        String adIdentifier = "user123";

        Collaborator collaborator = new Collaborator(
                adIdentifier,
                "John",
                "Doe",
                "john.doe@alltech.fr",
                "NIORT"
        );
        collaborator.setPersonalTools(new ArrayList<>());

        PersonalToolCreateRequest request = new PersonalToolCreateRequest(
                "My Dashboard",
                null,
                "https://example.com/dashboard",
                null,
                null
        );

        when(collaboratorRepository.findById(adIdentifier))
                .thenReturn(Optional.of(collaborator));

        when(collaboratorRepository.save(collaborator))
                .thenReturn(collaborator);

        CollaboratorToolResponse result =
                collaboratorService.addPersonalTool(adIdentifier, request);

        assertNotNull(result.toolId());
        assertTrue(result.visible());
        assertEquals(0, result.position());
        assertNull(result.description());

        verify(collaboratorRepository).save(collaborator);
    }

    @Test
    void shouldThrowExceptionWhenAddingPersonalToolToUnknownCollaborator() {
        String adIdentifier = "unknown";

        PersonalToolCreateRequest request = new PersonalToolCreateRequest(
                "My Dashboard",
                "Personal project dashboard",
                "https://example.com/dashboard",
                true,
                0
        );

        when(collaboratorRepository.findById(adIdentifier))
                .thenReturn(Optional.empty());

        assertThrows(
                CollaboratorNotFoundException.class,
                () -> collaboratorService.addPersonalTool(adIdentifier, request)
        );

        verify(collaboratorRepository).findById(adIdentifier);
        verify(collaboratorRepository, never()).save(any());
        verifyNoInteractions(toolRepository, collaboratorMapper);
    }

    @Test
    void shouldUpdateAllPersonalToolFields() {
        String adIdentifier = "user123";
        String toolId = "tool-123";

        Collaborator collaborator = new Collaborator(
                adIdentifier, "John", "Doe",
                "john.doe@alltech.fr", "NIORT"
        );

        PersonalTool personalTool = new PersonalTool(
                toolId, "Old name", "Old description",
                "https://old.example.com", true, 0
        );

        collaborator.setPersonalTools(new ArrayList<>(List.of(personalTool)));

        PersonalToolUpdateRequest request = new PersonalToolUpdateRequest(
                JsonNullable.of("New name"),
                JsonNullable.of("New description"),
                JsonNullable.of("https://new.example.com"),
                JsonNullable.of(false),
                JsonNullable.of(5)
        );

        when(collaboratorRepository.findById(adIdentifier))
                .thenReturn(Optional.of(collaborator));

        when(collaboratorRepository.save(collaborator))
                .thenReturn(collaborator);

        CollaboratorToolResponse result =
                collaboratorService.updatePersonalTool(adIdentifier, toolId, request);

        assertEquals("PERSONAL", result.type());
        assertEquals(toolId, result.toolId());
        assertEquals("New name", result.name());
        assertEquals("New description", result.description());
        assertEquals("https://new.example.com", result.url());
        assertFalse(result.visible());
        assertEquals(5, result.position());

        verify(collaboratorRepository).save(collaborator);
    }

    @Test
    void shouldUpdateOnlyProvidedPersonalToolFields() {
        String adIdentifier = "user123";
        String toolId = "tool-123";

        Collaborator collaborator = new Collaborator(
                adIdentifier, "John", "Doe",
                "john.doe@alltech.fr", "NIORT"
        );

        PersonalTool personalTool = new PersonalTool(
                toolId, "Original name", "Original description",
                "https://original.example.com", true, 2
        );

        collaborator.setPersonalTools(new ArrayList<>(List.of(personalTool)));

        PersonalToolUpdateRequest request = new PersonalToolUpdateRequest(
                JsonNullable.of("Updated name"),
                JsonNullable.undefined(),
                JsonNullable.undefined(),
                JsonNullable.undefined(),
                JsonNullable.undefined()
        );

        when(collaboratorRepository.findById(adIdentifier))
                .thenReturn(Optional.of(collaborator));

        when(collaboratorRepository.save(collaborator))
                .thenReturn(collaborator);

        CollaboratorToolResponse result =
                collaboratorService.updatePersonalTool(adIdentifier, toolId, request);

        assertEquals("Updated name", result.name());
        assertEquals("Original description", result.description());
        assertEquals("https://original.example.com", result.url());
        assertTrue(result.visible());
        assertEquals(2, result.position());

        verify(collaboratorRepository).save(collaborator);
    }

    @Test
    void shouldClearPersonalToolDescriptionWhenExplicitlySetToNull() {
        String adIdentifier = "user123";
        String toolId = "tool-123";

        Collaborator collaborator = new Collaborator(
                adIdentifier, "John", "Doe",
                "john.doe@alltech.fr", "NIORT"
        );

        PersonalTool personalTool = new PersonalTool(
                toolId, "My Tool", "Existing description",
                "https://example.com", true, 0
        );

        collaborator.setPersonalTools(new ArrayList<>(List.of(personalTool)));

        PersonalToolUpdateRequest request = new PersonalToolUpdateRequest(
                JsonNullable.undefined(),
                JsonNullable.of(null),
                JsonNullable.undefined(),
                JsonNullable.undefined(),
                JsonNullable.undefined()
        );

        when(collaboratorRepository.findById(adIdentifier))
                .thenReturn(Optional.of(collaborator));

        when(collaboratorRepository.save(collaborator))
                .thenReturn(collaborator);

        CollaboratorToolResponse result =
                collaboratorService.updatePersonalTool(adIdentifier, toolId, request);

        assertNull(result.description());

        verify(collaboratorRepository).save(collaborator);
    }

    @Test
    void shouldRejectInvalidPersonalToolValues() {
        String adIdentifier = "user123";
        String toolId = "tool-123";

        Collaborator collaborator = new Collaborator(
                adIdentifier, "John", "Doe",
                "john.doe@alltech.fr", "NIORT"
        );

        collaborator.setPersonalTools(new ArrayList<>(List.of(
                new PersonalTool(
                        toolId, "My Tool", "Description",
                        "https://example.com", true, 0
                )
        )));

        when(collaboratorRepository.findById(adIdentifier))
                .thenReturn(Optional.of(collaborator));

        List<PersonalToolUpdateRequest> invalidRequests = List.of(
                new PersonalToolUpdateRequest(
                        JsonNullable.of(" "),
                        JsonNullable.undefined(),
                        JsonNullable.undefined(),
                        JsonNullable.undefined(),
                        JsonNullable.undefined()
                ),
                new PersonalToolUpdateRequest(
                        JsonNullable.undefined(),
                        JsonNullable.undefined(),
                        JsonNullable.of(" "),
                        JsonNullable.undefined(),
                        JsonNullable.undefined()
                ),
                new PersonalToolUpdateRequest(
                        JsonNullable.undefined(),
                        JsonNullable.undefined(),
                        JsonNullable.undefined(),
                        JsonNullable.of(null),
                        JsonNullable.undefined()
                ),
                new PersonalToolUpdateRequest(
                        JsonNullable.undefined(),
                        JsonNullable.undefined(),
                        JsonNullable.undefined(),
                        JsonNullable.undefined(),
                        JsonNullable.of(-1)
                )
        );

        for (PersonalToolUpdateRequest request : invalidRequests) {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> collaboratorService.updatePersonalTool(
                            adIdentifier, toolId, request
                    )
            );
        }

        verify(collaboratorRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenPersonalToolNotFound() {
        String adIdentifier = "user123";

        Collaborator collaborator = new Collaborator(
                adIdentifier, "John", "Doe",
                "john.doe@alltech.fr", "NIORT"
        );

        collaborator.setPersonalTools(new ArrayList<>());

        PersonalToolUpdateRequest request = new PersonalToolUpdateRequest(
                JsonNullable.of("Updated name"),
                JsonNullable.undefined(),
                JsonNullable.undefined(),
                JsonNullable.undefined(),
                JsonNullable.undefined()
        );

        when(collaboratorRepository.findById(adIdentifier))
                .thenReturn(Optional.of(collaborator));

        assertThrows(
                IllegalArgumentException.class,
                () -> collaboratorService.updatePersonalTool(
                        adIdentifier, "unknown-tool", request
                )
        );

        verify(collaboratorRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenUpdatingPersonalToolOfUnknownCollaborator() {
        String adIdentifier = "unknown";

        PersonalToolUpdateRequest request = new PersonalToolUpdateRequest(
                JsonNullable.of("Updated name"),
                JsonNullable.undefined(),
                JsonNullable.undefined(),
                JsonNullable.undefined(),
                JsonNullable.undefined()
        );

        when(collaboratorRepository.findById(adIdentifier))
                .thenReturn(Optional.empty());

        assertThrows(
                CollaboratorNotFoundException.class,
                () -> collaboratorService.updatePersonalTool(
                        adIdentifier, "tool-123", request
                )
        );

        verify(collaboratorRepository, never()).save(any());
        verifyNoInteractions(toolRepository, collaboratorMapper);
    }

    @Test
    void deletePersonalTool_shouldRemoveToolAndSaveCollaborator() {
        PersonalTool toolToDelete = new PersonalTool();
        toolToDelete.setId("tool-1");
        toolToDelete.setName("Tool to delete");

        PersonalTool otherTool = new PersonalTool();
        otherTool.setId("tool-2");
        otherTool.setName("Tool to keep");

        Collaborator collaborator = new Collaborator();
        collaborator.setAdIdentifier("user-1");
        collaborator.setPersonalTools(new ArrayList<>(List.of(toolToDelete, otherTool)));

        when(collaboratorRepository.findById("user-1"))
                .thenReturn(Optional.of(collaborator));

        collaboratorService.deletePersonalTool("user-1", "tool-1");

        assertEquals(1, collaborator.getPersonalTools().size());
        assertEquals("tool-2", collaborator.getPersonalTools().get(0).getId());

        verify(collaboratorRepository).save(collaborator);
    }

    @Test
    void deletePersonalTool_shouldThrowWhenToolDoesNotExist() {
        Collaborator collaborator = new Collaborator();
        collaborator.setAdIdentifier("user-1");
        collaborator.setPersonalTools(new ArrayList<>());

        when(collaboratorRepository.findById("user-1"))
                .thenReturn(Optional.of(collaborator));

        assertThrows(
                IllegalArgumentException.class,
                () -> collaboratorService.deletePersonalTool("user-1", "unknown-tool")
        );

        verify(collaboratorRepository, never()).save(any(Collaborator.class));
    }

    @Test
    void deletePersonalTool_shouldThrowWhenCollaboratorDoesNotExist() {
        when(collaboratorRepository.findById("unknown-user"))
                .thenReturn(Optional.empty());

        assertThrows(
                CollaboratorNotFoundException.class,
                () -> collaboratorService.deletePersonalTool("unknown-user", "tool-1")
        );

        verify(collaboratorRepository, never()).save(any(Collaborator.class));
    }

    @Test
    void shouldReplaceToolPreferencesAndPreservePersonalTools() {
        String adIdentifier = "user123";

        Collaborator collaborator = new Collaborator(
                adIdentifier, "John", "Doe",
                "john.doe@alltech.fr", "NIORT"
        );

        collaborator.setToolPreferences(new ArrayList<>(List.of(
                new ToolPreference("old-tool", false, 5)
        )));

        PersonalTool personalTool = new PersonalTool(
                "personal-1", "My Tool", "Description",
                "https://example.com", true, 2
        );
        collaborator.setPersonalTools(new ArrayList<>(List.of(personalTool)));

        List<ToolPreferenceUpdateRequest> requests = List.of(
                new ToolPreferenceUpdateRequest("teams", false, 1),
                new ToolPreferenceUpdateRequest("moocit", true, 2)
        );

        when(collaboratorRepository.findById(adIdentifier))
                .thenReturn(Optional.of(collaborator));

        when(toolRepository.findAll()).thenReturn(List.of(
                new Tool("teams", "Teams", "Communication", "https://teams.example.com"),
                new Tool("moocit", "MOOCit", "Learning", "https://moocit.example.com")
        ));

        collaboratorService.updateToolPreferences(adIdentifier, requests);

        assertEquals(2, collaborator.getToolPreferences().size());

        assertEquals("teams", collaborator.getToolPreferences().get(0).getToolId());
        assertFalse(collaborator.getToolPreferences().get(0).isVisible());
        assertEquals(1, collaborator.getToolPreferences().get(0).getPosition());

        assertEquals("moocit", collaborator.getToolPreferences().get(1).getToolId());
        assertTrue(collaborator.getToolPreferences().get(1).isVisible());
        assertEquals(2, collaborator.getToolPreferences().get(1).getPosition());

        assertEquals(1, collaborator.getPersonalTools().size());
        assertSame(personalTool, collaborator.getPersonalTools().get(0));

        verify(collaboratorRepository).save(collaborator);
    }

    @Test
    void shouldClearToolPreferencesWhenRequestIsEmpty() {
        String adIdentifier = "user123";

        Collaborator collaborator = new Collaborator(
                adIdentifier, "John", "Doe",
                "john.doe@alltech.fr", "NIORT"
        );

        collaborator.setToolPreferences(new ArrayList<>(List.of(
                new ToolPreference("teams", false, 3)
        )));

        when(collaboratorRepository.findById(adIdentifier))
                .thenReturn(Optional.of(collaborator));

        when(toolRepository.findAll()).thenReturn(List.of());

        collaboratorService.updateToolPreferences(adIdentifier, List.of());

        assertTrue(collaborator.getToolPreferences().isEmpty());

        verify(collaboratorRepository).save(collaborator);
    }

    @Test
    void shouldRejectDuplicateToolPreferences() {
        String adIdentifier = "user123";

        Collaborator collaborator = new Collaborator(
                adIdentifier, "John", "Doe",
                "john.doe@alltech.fr", "NIORT"
        );

        List<ToolPreferenceUpdateRequest> requests = List.of(
                new ToolPreferenceUpdateRequest("teams", true, 0),
                new ToolPreferenceUpdateRequest("teams", false, 1)
        );

        when(collaboratorRepository.findById(adIdentifier))
                .thenReturn(Optional.of(collaborator));

        assertThrows(
                IllegalArgumentException.class,
                () -> collaboratorService.updateToolPreferences(adIdentifier, requests)
        );

        verify(toolRepository, never()).findAll();
        verify(collaboratorRepository, never()).save(any());
    }

    @Test
    void shouldRejectPreferencesForUnknownOfficialTools() {
        String adIdentifier = "user123";

        Collaborator collaborator = new Collaborator(
                adIdentifier, "John", "Doe",
                "john.doe@alltech.fr", "NIORT"
        );

        List<ToolPreferenceUpdateRequest> requests = List.of(
                new ToolPreferenceUpdateRequest("unknown-tool", true, 0)
        );

        when(collaboratorRepository.findById(adIdentifier))
                .thenReturn(Optional.of(collaborator));

        when(toolRepository.findAll()).thenReturn(List.of(
                new Tool("teams", "Teams", "Communication", "https://teams.example.com")
        ));

        assertThrows(
                IllegalArgumentException.class,
                () -> collaboratorService.updateToolPreferences(adIdentifier, requests)
        );

        verify(collaboratorRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenUpdatingPreferencesOfUnknownCollaborator() {
        String adIdentifier = "unknown";

        when(collaboratorRepository.findById(adIdentifier))
                .thenReturn(Optional.empty());

        assertThrows(
                CollaboratorNotFoundException.class,
                () -> collaboratorService.updateToolPreferences(
                        adIdentifier,
                        List.of(new ToolPreferenceUpdateRequest("teams", true, 0))
                )
        );

        verify(collaboratorRepository, never()).save(any());
        verifyNoInteractions(toolRepository);
    }
}