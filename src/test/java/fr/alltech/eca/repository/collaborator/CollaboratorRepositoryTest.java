package fr.alltech.eca.repository.collaborator;

import fr.alltech.eca.model.collaborator.Collaborator;
import fr.alltech.eca.model.collaborator.PersonalTool;
import fr.alltech.eca.model.collaborator.Tag;
import fr.alltech.eca.model.collaborator.ToolPreference;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.mongodb.test.autoconfigure.DataMongoTest;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataMongoTest
class CollaboratorRepositoryTest {

    @Autowired
    private CollaboratorRepository collaboratorRepository;

    private String adIdentifier;

    @BeforeEach
    void setUp() {
        adIdentifier = "TEST-" + UUID.randomUUID();
    }

    @AfterEach
    void tearDown() {
        collaboratorRepository.deleteById(adIdentifier);
    }

    private Collaborator createCollaborator() {
        Collaborator collaborator = new Collaborator(
                adIdentifier,
                "Jean",
                "Dupont",
                "jean.dupont@test.fr",
                "NIORT"
        );

        collaborator.setPresentation("Java developer.");
        collaborator.setPhotoUrl("https://example.com/jean.jpg");
        collaborator.setOnboardingCompleted(true);

        return collaborator;
    }

    @Test
    void shouldSaveAndRetrieveCollaborator() {
        Collaborator collaborator = createCollaborator();

        collaboratorRepository.save(collaborator);

        var result = collaboratorRepository.findById(adIdentifier);

        assertThat(result).isPresent();
        assertThat(result.get().getAdIdentifier()).isEqualTo(adIdentifier);
        assertThat(result.get().getFirstName()).isEqualTo("Jean");
        assertThat(result.get().getLastName()).isEqualTo("Dupont");
        assertThat(result.get().getEmail()).isEqualTo("jean.dupont@test.fr");
        assertThat(result.get().getAgencyCode()).isEqualTo("NIORT");
    }

    @Test
    void shouldReturnEmptyWhenCollaboratorDoesNotExist() {
        assertThat(collaboratorRepository.findById(adIdentifier)).isEmpty();
    }

    @Test
    void shouldUpdateCollaborator() {
        Collaborator collaborator = createCollaborator();
        collaboratorRepository.save(collaborator);

        collaborator.setPresentation("Updated presentation.");
        collaborator.setOnboardingCompleted(false);

        collaboratorRepository.save(collaborator);

        var result = collaboratorRepository.findById(adIdentifier);

        assertThat(result).isPresent();
        assertThat(result.get().getPresentation()).isEqualTo("Updated presentation.");
        assertThat(result.get().isOnboardingCompleted()).isFalse();
    }

    @Test
    void shouldDeleteCollaborator() {
        collaboratorRepository.save(createCollaborator());

        collaboratorRepository.deleteById(adIdentifier);

        assertThat(collaboratorRepository.findById(adIdentifier)).isEmpty();
    }

    @Test
    void shouldCheckIfCollaboratorExists() {
        collaboratorRepository.save(createCollaborator());

        assertThat(collaboratorRepository.existsById(adIdentifier)).isTrue();
    }

    @Test
    void shouldPersistEmbeddedStructures() {
        Collaborator collaborator = createCollaborator();

        Tag tag = new Tag();
        tag.setType("competence");
        tag.setValue("Java");

        ToolPreference preference = new ToolPreference();
        preference.setToolId("TEAMS");
        preference.setVisible(true);
        preference.setPosition(0);

        PersonalTool personalTool = new PersonalTool();
        personalTool.setName("Personal Dashboard");
        personalTool.setDescription("Project tracking dashboard");
        personalTool.setUrl("https://example.com/dashboard");

        collaborator.setTags(List.of(tag));
        collaborator.setToolPreferences(List.of(preference));
        collaborator.setPersonalTools(List.of(personalTool));

        collaboratorRepository.save(collaborator);

        var result = collaboratorRepository.findById(adIdentifier);

        assertThat(result).isPresent();

        Collaborator saved = result.get();

        assertThat(saved.getTags())
                .hasSize(1)
                .first()
                .satisfies(savedTag -> {
                    assertThat(savedTag.getType()).isEqualTo("competence");
                    assertThat(savedTag.getValue()).isEqualTo("Java");
                });

        assertThat(saved.getToolPreferences())
                .hasSize(1)
                .first()
                .satisfies(savedPreference -> {
                    assertThat(savedPreference.getToolId()).isEqualTo("TEAMS");
                    assertThat(savedPreference.isVisible()).isTrue();
                    assertThat(savedPreference.getPosition()).isZero();
                });

        assertThat(saved.getPersonalTools())
                .hasSize(1)
                .first()
                .satisfies(savedTool -> {
                    assertThat(savedTool.getName()).isEqualTo("Personal Dashboard");
                    assertThat(savedTool.getDescription())
                            .isEqualTo("Project tracking dashboard");
                    assertThat(savedTool.getUrl())
                            .isEqualTo("https://example.com/dashboard");
                });
    }
}