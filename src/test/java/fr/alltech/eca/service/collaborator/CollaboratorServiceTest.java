package fr.alltech.eca.service.collaborator;

import fr.alltech.eca.exception.CollaboratorNotFoundException;
import fr.alltech.eca.model.collaborator.Collaborator;
import fr.alltech.eca.repository.collaborator.CollaboratorRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CollaboratorServiceTest {

    @Mock
    private CollaboratorRepository collaboratorRepository;

    @InjectMocks
    private CollaboratorService collaboratorService;

    @Test
    void shouldReturnCollaboratorWhenFound() {
        // Arrange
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

        // Act
        Collaborator result =
                collaboratorService.getCollaboratorById(adIdentifier);

        // Assert
        assertNotNull(result);
        assertEquals(adIdentifier, result.getAdIdentifier());
        assertEquals("John", result.getFirstName());

        verify(collaboratorRepository).findById(adIdentifier);
    }

    @Test
    void shouldThrowExceptionWhenCollaboratorNotFound() {
        // Arrange
        String adIdentifier = "unknown";

        when(collaboratorRepository.findById(adIdentifier))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                CollaboratorNotFoundException.class,
                () -> collaboratorService.getCollaboratorById(adIdentifier)
        );

        verify(collaboratorRepository).findById(adIdentifier);
    }
}