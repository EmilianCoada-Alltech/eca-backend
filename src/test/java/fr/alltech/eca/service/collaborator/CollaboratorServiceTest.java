package fr.alltech.eca.service.collaborator;

import fr.alltech.eca.dto.collaborator.CollaboratorProfileResponse;
import fr.alltech.eca.dto.collaborator.CollaboratorToolResponse;
import fr.alltech.eca.exception.CollaboratorNotFoundException;
import fr.alltech.eca.mapper.collaborator.CollaboratorMapper;
import fr.alltech.eca.model.collaborator.Collaborator;
import fr.alltech.eca.model.collaborator.PersonalTool;
import fr.alltech.eca.model.collaborator.ToolPreference;
import fr.alltech.eca.model.tool.Tool;
import fr.alltech.eca.repository.collaborator.CollaboratorRepository;
import fr.alltech.eca.repository.tool.ToolRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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

        CollaboratorProfileResponse expectedResponse =
                new CollaboratorProfileResponse(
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

        when(collaboratorMapper.toProfileResponse(collaborator, expectedTools))
                .thenReturn(expectedResponse);

        CollaboratorProfileResponse result =
                collaboratorService.getCollaboratorProfile(adIdentifier);

        assertNotNull(result);
        assertEquals(expectedResponse, result);

        assertEquals(1, result.tools().size());
        assertEquals("teams", result.tools().get(0).toolId());
        assertTrue(result.tools().get(0).visible());
        assertEquals(0, result.tools().get(0).position());

        verify(collaboratorRepository).findById(adIdentifier);
        verify(toolRepository).findAll();
        verify(collaboratorMapper).toProfileResponse(collaborator, expectedTools);
    }

    @Test
    void shouldThrowExceptionWhenProfileCollaboratorNotFound() {
        String adIdentifier = "unknown";

        when(collaboratorRepository.findById(adIdentifier))
                .thenReturn(Optional.empty());

        assertThrows(
                CollaboratorNotFoundException.class,
                () -> collaboratorService.getCollaboratorProfile(adIdentifier)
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

            CollaboratorToolResponse teamsResponse = tools.get(0);
            assertEquals("teams", teamsResponse.toolId());
            assertFalse(teamsResponse.visible());
            assertEquals(3, teamsResponse.position());

            CollaboratorToolResponse moocitResponse = tools.get(1);
            assertEquals("moocit", moocitResponse.toolId());
            assertTrue(moocitResponse.visible());
            assertEquals(0, moocitResponse.position());

            return null;
        }).when(collaboratorMapper)
                .toProfileResponse(eq(collaborator), anyList());

        collaboratorService.getCollaboratorProfile(adIdentifier);

        verify(collaboratorMapper).toProfileResponse(eq(collaborator), anyList());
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
            assertNull(personalTool.toolId());
            assertEquals("My Tool", personalTool.name());
            assertEquals("Personal development tool", personalTool.description());
            assertEquals("https://example.com/tool", personalTool.url());
            assertTrue(personalTool.visible());
            assertEquals(2, personalTool.position());

            return null;
        }).when(collaboratorMapper)
                .toProfileResponse(eq(collaborator), anyList());

        collaboratorService.getCollaboratorProfile(adIdentifier);

        verify(collaboratorMapper).toProfileResponse(eq(collaborator), anyList());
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
                .toProfileResponse(eq(collaborator), anyList());

        collaboratorService.getCollaboratorProfile(adIdentifier);

        verify(collaboratorMapper).toProfileResponse(eq(collaborator), anyList());
    }
}