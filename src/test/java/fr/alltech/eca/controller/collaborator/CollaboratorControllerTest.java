package fr.alltech.eca.controller.collaborator;

import fr.alltech.eca.dto.collaborator.CollaboratorPersonalProfileResponse;
import fr.alltech.eca.service.collaborator.CollaboratorService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.security.Principal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
        when(collaboratorService.getCollaboratorProfile(adIdentifier))
                .thenReturn(expectedResponse);

        CollaboratorPersonalProfileResponse result =
                collaboratorController.getMyProfile(principal);

        assertEquals(expectedResponse, result);

        verify(principal).getName();
        verify(collaboratorService).getCollaboratorProfile(adIdentifier);
    }
}