
package fr.alltech.eca.service.collaborator;

import fr.alltech.eca.model.collaborator.Collaborator;
import fr.alltech.eca.model.collaborator.PersonalTool;
import fr.alltech.eca.model.collaborator.Tag;
import fr.alltech.eca.model.collaborator.ToolPreference;
import fr.alltech.eca.repository.collaborator.CollaboratorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CollaboratorServiceTest {

    @Mock
    private CollaboratorRepository collaboratorRepository;

    @InjectMocks
    private CollaboratorService collaboratorService;

    private Collaborator collaborator;

    @BeforeEach
    void setUp() {
        collaborator = new Collaborator(
                "john.doe",
                "John",
                "Doe",
                "john.doe@alltech.fr",
                "NIORT"
        );

        collaborator.setPresentation("Java developer at Alltech");
        collaborator.setPhotoUrl("https://example.com/john-doe.jpg");
        collaborator.setOnboardingCompleted(true);

        collaborator.setTags(List.of(
                new Tag("profession", "Developer"),
                new Tag("competence", "Java"),
                new Tag("client", "Client A")
        ));

        collaborator.setToolPreferences(List.of(
                new ToolPreference("teams", true, 0),
                new ToolPreference("moocit", false, 1)
        ));

        collaborator.setPersonalTools(List.of(
                new PersonalTool(
                        "My documentation",
                        "Technical documentation",
                        "https://example.com/docs",
                        true,
                        0
                )
        ));
    }

    @Test
    void shouldReturnAllCollaboratorsSortedByLastNameAndFirstName() {
        Sort expectedSort = Sort.by(
                Sort.Order.asc("lastName"),
                Sort.Order.asc("firstName")
        );

        when(collaboratorRepository.findAll(expectedSort))
                .thenReturn(List.of(collaborator));

        List<Collaborator> result = collaboratorService.getAllCollaborators();

        assertThat(result)
                .hasSize(1)
                .containsExactly(collaborator);

        assertThat(result.getFirst().getAdIdentifier()).isEqualTo("john.doe");
        assertThat(result.getFirst().getTags()).hasSize(3);
        assertThat(result.getFirst().getToolPreferences()).hasSize(2);
        assertThat(result.getFirst().getPersonalTools()).hasSize(1);

        verify(collaboratorRepository).findAll(expectedSort);
    }

    @Test
    void shouldReturnEmptyListWhenNoCollaboratorsExist() {
        Sort expectedSort = Sort.by(
                Sort.Order.asc("lastName"),
                Sort.Order.asc("firstName")
        );

        when(collaboratorRepository.findAll(expectedSort))
                .thenReturn(List.of());

        List<Collaborator> result = collaboratorService.getAllCollaborators();

        assertThat(result).isEmpty();

        verify(collaboratorRepository).findAll(expectedSort);
    }

    @Test
    void shouldReturnCollaboratorWhenIdExists() {
        String adIdentifier = collaborator.getAdIdentifier();

        when(collaboratorRepository.findById(adIdentifier))
                .thenReturn(Optional.of(collaborator));

        Optional<Collaborator> result = collaboratorService.findById(adIdentifier);

        assertThat(result).isPresent();
        assertThat(result.orElseThrow()).isSameAs(collaborator);
        assertThat(result.orElseThrow().getFirstName()).isEqualTo("John");
        assertThat(result.orElseThrow().getLastName()).isEqualTo("Doe");
        assertThat(result.orElseThrow().getTags()).hasSize(3);
        assertThat(result.orElseThrow().getToolPreferences()).hasSize(2);
        assertThat(result.orElseThrow().getPersonalTools()).hasSize(1);

        verify(collaboratorRepository).findById(adIdentifier);
    }

    @Test
    void shouldReturnEmptyWhenCollaboratorDoesNotExist() {
        when(collaboratorRepository.findById("unknown.user"))
                .thenReturn(Optional.empty());

        Optional<Collaborator> result = collaboratorService.findById("unknown.user");

        assertThat(result).isEmpty();

        verify(collaboratorRepository).findById("unknown.user");
    }
}
