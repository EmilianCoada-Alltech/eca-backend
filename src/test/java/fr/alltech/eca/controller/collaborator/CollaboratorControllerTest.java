package fr.alltech.eca.controller.collaborator;

import fr.alltech.eca.dto.collaborator.directory.CollaboratorDirectoryResponse;
import fr.alltech.eca.dto.collaborator.profile.CollaboratorPersonalProfileResponse;
import fr.alltech.eca.dto.collaborator.profile.CollaboratorProfileUpdateRequest;
import fr.alltech.eca.dto.collaborator.profile.CollaboratorPublicProfileResponse;
import fr.alltech.eca.dto.collaborator.tool.CollaboratorToolResponse;
import fr.alltech.eca.dto.collaborator.tool.PersonalToolUpdateRequest;
import fr.alltech.eca.dto.collaborator.tool.ToolPreferenceUpdateRequest;
import fr.alltech.eca.dto.tool.PersonalToolCreateRequest;
import fr.alltech.eca.exception.CollaboratorNotFoundException;
import fr.alltech.eca.service.collaborator.CollaboratorService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.databind.node.JsonNodeFactory;

import java.security.Principal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CollaboratorControllerTest {

    @Mock
    private CollaboratorService collaboratorService;

    @Mock
    private Principal principal;

    @InjectMocks
    private CollaboratorController collaboratorController;

    @Test
    void shouldReturnAuthenticatedCollaboratorProfile() {
        String adIdentifier = "user123";

        CollaboratorPersonalProfileResponse expectedResponse =
                new CollaboratorPersonalProfileResponse(
                        adIdentifier,
                        "John",
                        "Doe",
                        "john.doe@alltech.fr",
                        "NIORT",
                        null,
                        null,
                        true,
                        List.of(),
                        List.of()
                );

        when(principal.getName()).thenReturn(adIdentifier);
        when(collaboratorService.getCollaboratorPersonalProfile(adIdentifier))
                .thenReturn(expectedResponse);

        CollaboratorPersonalProfileResponse result =
                collaboratorController.getMyProfile(principal);

        assertEquals(expectedResponse, result);

        verify(principal).getName();
        verify(collaboratorService).getCollaboratorPersonalProfile(adIdentifier);
    }

    @Test
    void shouldReturnCollaboratorPublicProfile() {
        String adIdentifier = "user456";

        CollaboratorPublicProfileResponse expectedResponse =
                new CollaboratorPublicProfileResponse(
                        adIdentifier,
                        "Jane",
                        "Doe",
                        "NIORT",
                        "Experienced Java developer",
                        null,
                        List.of(),
                        List.of()
                );

        when(collaboratorService.getCollaboratorPublicProfile(adIdentifier))
                .thenReturn(expectedResponse);

        CollaboratorPublicProfileResponse result =
                collaboratorController.getCollaboratorPublicProfile(adIdentifier);

        assertEquals(expectedResponse, result);

        verify(collaboratorService).getCollaboratorPublicProfile(adIdentifier);
    }

    @Test
    void shouldThrowExceptionWhenPublicProfileCollaboratorNotFound() {
        String adIdentifier = "unknown";

        when(collaboratorService.getCollaboratorPublicProfile(adIdentifier))
                .thenThrow(new CollaboratorNotFoundException(adIdentifier));

        assertThrows(
                CollaboratorNotFoundException.class,
                () -> collaboratorController.getCollaboratorPublicProfile(adIdentifier)
        );

        verify(collaboratorService).getCollaboratorPublicProfile(adIdentifier);
    }

    @Test
    void shouldReturnCollaboratorDirectoryResults() {
        String query = "Java NIORT";

        List<CollaboratorDirectoryResponse> expectedResponse = List.of(
                new CollaboratorDirectoryResponse(
                        "user123",
                        "John",
                        "Doe",
                        "NIORT",
                        List.of("Backend Developer"),
                        "https://example.com/photo.jpg",
                        "Java developer",
                        List.of("Java", "Spring Boot")
                )
        );

        when(collaboratorService.searchCollaborators(query))
                .thenReturn(expectedResponse);

        List<CollaboratorDirectoryResponse> result =
                collaboratorController.searchCollaborators(query);

        assertEquals(expectedResponse, result);

        verify(collaboratorService).searchCollaborators(query);
    }

    @Test
    void shouldReturnEmptyListWhenNoCollaboratorsMatch() {
        String query = "UnknownSubject";

        when(collaboratorService.searchCollaborators(query))
                .thenReturn(List.of());

        List<CollaboratorDirectoryResponse> result =
                collaboratorController.searchCollaborators(query);

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(collaboratorService).searchCollaborators(query);
    }

    @Test
    void shouldPassEmptyQueryToService() {
        when(collaboratorService.searchCollaborators(""))
                .thenReturn(List.of());

        List<CollaboratorDirectoryResponse> result =
                collaboratorController.searchCollaborators("");

        assertTrue(result.isEmpty());

        verify(collaboratorService).searchCollaborators("");
    }

    @Test
    void shouldUpdateAuthenticatedCollaboratorProfile() {
        String adIdentifier = "user123";

        CollaboratorProfileUpdateRequest request =
                new CollaboratorProfileUpdateRequest(
                        JsonNodeFactory.instance.stringNode("Updated presentation"),
                        JsonNodeFactory.instance.stringNode("https://example.com/new-photo.jpg"),
                        null,
                        null
                );

        CollaboratorPersonalProfileResponse expectedResponse =
                new CollaboratorPersonalProfileResponse(
                        adIdentifier,
                        "John",
                        "Doe",
                        "john.doe@alltech.fr",
                        "NIORT",
                        "Updated presentation",
                        null,
                        true,
                        List.of(),
                        List.of()
                );

        when(principal.getName()).thenReturn(adIdentifier);

        when(collaboratorService.updateMyProfile(adIdentifier, request))
                .thenReturn(expectedResponse);

        CollaboratorPersonalProfileResponse result =
                collaboratorController.updateMyProfile(principal, request);

        assertEquals(expectedResponse, result);

        verify(principal).getName();
        verify(collaboratorService).updateMyProfile(adIdentifier, request);
    }

    @Test
    void shouldAddPersonalToolToAuthenticatedCollaborator() {
        String adIdentifier = "user123";

        PersonalToolCreateRequest request = new PersonalToolCreateRequest(
                "My Dashboard",
                "Personal project dashboard",
                "https://example.com/dashboard",
                true,
                2
        );

        CollaboratorToolResponse expectedResponse = new CollaboratorToolResponse(
                "PERSONAL",
                "tool123",
                "My Dashboard",
                "Personal project dashboard",
                "https://example.com/dashboard",
                true,
                2
        );

        when(principal.getName()).thenReturn(adIdentifier);
        when(collaboratorService.addPersonalTool(adIdentifier, request))
                .thenReturn(expectedResponse);

        CollaboratorToolResponse result =
                collaboratorController.addPersonalTool(principal, request);

        assertEquals(expectedResponse, result);

        verify(principal).getName();
        verify(collaboratorService).addPersonalTool(adIdentifier, request);
    }

    @Test
    void shouldUpdatePersonalToolOfAuthenticatedCollaborator() {
        String adIdentifier = "user123";
        String toolId = "tool123";

        PersonalToolUpdateRequest request = new PersonalToolUpdateRequest(
                JsonNodeFactory.instance.stringNode("Updated Dashboard"),
                null,
                JsonNodeFactory.instance.stringNode("https://example.com/updated"),
                JsonNodeFactory.instance.booleanNode(false),
                JsonNodeFactory.instance.numberNode(3)
        );

        CollaboratorToolResponse expectedResponse = new CollaboratorToolResponse(
                "PERSONAL",
                toolId,
                "Updated Dashboard",
                "Personal project dashboard",
                "https://example.com/updated",
                false,
                3
        );

        when(principal.getName()).thenReturn(adIdentifier);

        when(collaboratorService.updatePersonalTool(adIdentifier, toolId, request))
                .thenReturn(expectedResponse);

        CollaboratorToolResponse result =
                collaboratorController.updatePersonalTool(principal, toolId, request);

        assertEquals(expectedResponse, result);

        verify(principal).getName();
        verify(collaboratorService).updatePersonalTool(adIdentifier, toolId, request);
    }

    @Test
    void shouldDeletePersonalToolOfAuthenticatedCollaborator() {
        String adIdentifier = "user123";
        String toolId = "tool123";

        when(principal.getName()).thenReturn(adIdentifier);

        collaboratorController.deletePersonalTool(principal, toolId);

        verify(principal).getName();
        verify(collaboratorService).deletePersonalTool(adIdentifier, toolId);
    }

    @Test
    void shouldUpdateToolPreferencesOfAuthenticatedCollaborator() {
        String adIdentifier = "user123";

        List<ToolPreferenceUpdateRequest> requests = List.of(
                new ToolPreferenceUpdateRequest("teams", false, 1),
                new ToolPreferenceUpdateRequest("moocit", true, 2)
        );

        when(principal.getName()).thenReturn(adIdentifier);

        collaboratorController.updateToolPreferences(principal, requests);

        verify(principal).getName();
        verify(collaboratorService).updateToolPreferences(adIdentifier, requests);
    }
}