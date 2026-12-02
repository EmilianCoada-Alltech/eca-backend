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

/**
 * Tests unitaires du contrôleur des collaborateurs.
 * Vérifie le comportement des endpoints en simulant les dépendances
 * et en contrôlant les interactions avec le service.
 */
@ExtendWith(MockitoExtension.class)
class CollaboratorControllerTest {

    @Mock
    private CollaboratorService collaboratorService;

    @Mock
    private Principal principal;

    @InjectMocks
    private CollaboratorController collaboratorController;

    /**
     * Vérifie que le profil personnel du collaborateur authentifié est retourné
     * à partir de l'identifiant fourni par le principal.
     */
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

    /**
     * Vérifie que le profil public d'un collaborateur est retourné
     * à partir de son identifiant.
     */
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

    /**
     * Vérifie que l'exception CollaboratorNotFoundException est propagée
     * lorsque le collaborateur demandé n'existe pas.
     */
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

    /**
     * Vérifie que les résultats de recherche de l'annuaire sont retournés
     * tels que fournis par le service.
     */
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

    /**
     * Vérifie qu'une recherche ne correspondant à aucun collaborateur
     * retourne une liste vide plutôt que null.
     */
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

    /**
     * Vérifie qu'une requête de recherche vide est transmise au service
     * sans être modifiée par le contrôleur.
     */
    @Test
    void shouldPassEmptyQueryToService() {
        when(collaboratorService.searchCollaborators(""))
                .thenReturn(List.of());

        List<CollaboratorDirectoryResponse> result =
                collaboratorController.searchCollaborators("");

        assertTrue(result.isEmpty());

        verify(collaboratorService).searchCollaborators("");
    }

    /**
     * Vérifie que la mise à jour du profil personnel utilise l'identifiant
     * du collaborateur authentifié et transmet la demande au service.
     */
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

    /**
     * Vérifie qu'un outil personnel peut être ajouté au profil
     * du collaborateur authentifié.
     */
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

    /**
     * Vérifie que la mise à jour d'un outil personnel transmet au service
     * l'identifiant du collaborateur authentifié, l'identifiant de l'outil
     * et les champs à modifier.
     */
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

    /**
     * Vérifie que la suppression d'un outil personnel est transmise au service
     * avec l'identifiant du collaborateur authentifié et celui de l'outil.
     */
    @Test
    void shouldDeletePersonalToolOfAuthenticatedCollaborator() {
        String adIdentifier = "user123";
        String toolId = "tool123";

        when(principal.getName()).thenReturn(adIdentifier);

        collaboratorController.deletePersonalTool(principal, toolId);

        verify(principal).getName();
        verify(collaboratorService).deletePersonalTool(adIdentifier, toolId);
    }

    /**
     * Vérifie que la mise à jour des préférences d'outils officiels
     * utilise l'identifiant du collaborateur authentifié et transmet
     * la liste des préférences au service.
     */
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