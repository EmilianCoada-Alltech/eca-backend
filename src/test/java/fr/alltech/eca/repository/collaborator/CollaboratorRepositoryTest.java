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

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataMongoTest
class CollaboratorRepositoryTest {

    @Autowired
    private CollaboratorRepository collaboratorRepository;

    private String adIdentifier;

    private final List<String> createdSearchIds = new ArrayList<>();

    @BeforeEach
    void setUp() {
        adIdentifier = "TEST-" + UUID.randomUUID();
    }

    @AfterEach
    void tearDown() {
        collaboratorRepository.deleteById(adIdentifier);
        collaboratorRepository.deleteAllById(createdSearchIds);
        createdSearchIds.clear();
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

    private Collaborator createSearchCollaborator(
            String firstName,
            String lastName,
            String agencyCode,
            String presentation,
            List<Tag> tags
    ) {
        String id = "SEARCH-" + UUID.randomUUID();

        Collaborator collaborator = new Collaborator(
                id,
                firstName,
                lastName,
                id.toLowerCase() + "@test.fr",
                agencyCode
        );

        collaborator.setPresentation(presentation);
        collaborator.setTags(tags);

        createdSearchIds.add(id);

        return collaboratorRepository.save(collaborator);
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
        personalTool.setId(UUID.randomUUID().toString());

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

    @Test
    void shouldFindCollaboratorByFirstName() {
        Collaborator collaborator = createSearchCollaborator(
                "Jean",
                "Dupont",
                "NIORT",
                "Backend developer",
                List.of()
        );

        List<Collaborator> results =
                collaboratorRepository.search("Jean");

        assertThat(results)
                .extracting(Collaborator::getAdIdentifier)
                .contains(collaborator.getAdIdentifier());
    }

    @Test
    void shouldFindCollaboratorByLastName() {
        Collaborator collaborator = createSearchCollaborator(
                "Jean",
                "Dupont",
                "NIORT",
                "Backend developer",
                List.of()
        );

        List<Collaborator> results =
                collaboratorRepository.search("Dupont");

        assertThat(results)
                .extracting(Collaborator::getAdIdentifier)
                .contains(collaborator.getAdIdentifier());
    }

    @Test
    void shouldFindCollaboratorByAgency() {
        Collaborator collaborator = createSearchCollaborator(
                "Jean",
                "Dupont",
                "NIORT",
                "Backend developer",
                List.of()
        );

        List<Collaborator> results =
                collaboratorRepository.search("NIORT");

        assertThat(results)
                .extracting(Collaborator::getAdIdentifier)
                .contains(collaborator.getAdIdentifier());
    }

    @Test
    void shouldNotFindCollaboratorByPresentation() {
        Collaborator collaborator = createSearchCollaborator(
                "Jean",
                "Dupont",
                "NIORT",
                "Java Spring Boot specialist",
                List.of()
        );

        List<Collaborator> results =
                collaboratorRepository.search("Spring Boot");

        assertThat(results)
                .extracting(Collaborator::getAdIdentifier)
                .doesNotContain(collaborator.getAdIdentifier());
    }

    @Test
    void shouldFindCollaboratorByTagValue() {
        Collaborator collaborator = createSearchCollaborator(
                "Jean",
                "Dupont",
                "NIORT",
                "Backend developer",
                List.of(new Tag("SOLICITABLE", "Java"))
        );

        List<Collaborator> results =
                collaboratorRepository.search("Java");

        assertThat(results)
                .extracting(Collaborator::getAdIdentifier)
                .contains(collaborator.getAdIdentifier());
    }

    @Test
    void shouldSearchWithoutCaseSensitivity() {
        Collaborator collaborator = createSearchCollaborator(
                "Jean",
                "Dupont",
                "NIORT",
                "Backend developer",
                List.of(new Tag("SOLICITABLE", "Java"))
        );

        List<Collaborator> results =
                collaboratorRepository.search("java");

        assertThat(results)
                .extracting(Collaborator::getAdIdentifier)
                .contains(collaborator.getAdIdentifier());
    }

    @Test
    void shouldReturnAllCollaboratorsWhenSearchIsEmpty() {
        Collaborator first = createSearchCollaborator(
                "Jean", "Dupont", "NIORT", null, List.of()
        );

        Collaborator second = createSearchCollaborator(
                "Marie", "Martin", "NANTES", null, List.of()
        );

        List<Collaborator> results =
                collaboratorRepository.search("");

        assertThat(results)
                .extracting(Collaborator::getAdIdentifier)
                .contains(first.getAdIdentifier(), second.getAdIdentifier());
    }

    @Test
    void shouldReturnCollaboratorsInAlphabeticalOrder() {
        // Deliberately create them in a different order from the expected result.
        Collaborator third = createSearchCollaborator(
                "Alice", "Martin", "NIORT",
                "directory-search-order-marker", List.of()
        );

        Collaborator first = createSearchCollaborator(
                "Jean", "Bernard", "NIORT",
                "directory-search-order-marker", List.of()
        );

        Collaborator fourth = createSearchCollaborator(
                "Alice", "Dupont", "NIORT",
                "directory-search-order-marker", List.of()
        );

        Collaborator second = createSearchCollaborator(
                "Marie", "Dupont", "NIORT",
                "directory-search-order-marker", List.of()
        );

        List<Collaborator> results =
                collaboratorRepository.search("NIORT");

        assertThat(results)
                .extracting(Collaborator::getAdIdentifier)
                .containsExactly(
                        first.getAdIdentifier(),
                        fourth.getAdIdentifier(),
                        second.getAdIdentifier(),
                        third.getAdIdentifier()
                );
    }

    @Test
    void shouldFindCollaboratorWithSolicitableTag() {
        Collaborator collaborator = createSearchCollaborator(
                "Jean",
                "Dupont",
                "NIORT",
                "Backend developer",
                List.of(new Tag("SOLICITABLE", "Java"))
        );

        List<Collaborator> results =
                collaboratorRepository.search("Java");

        assertThat(results)
                .extracting(Collaborator::getAdIdentifier)
                .contains(collaborator.getAdIdentifier());
    }

    @Test
    void shouldNotFindCollaboratorWithExpertiseTagOnly() {
        Collaborator collaborator = createSearchCollaborator(
                "Marie",
                "Martin",
                "NANTES",
                "Software developer",
                List.of(new Tag("EXPERTISE", "Java"))
        );

        List<Collaborator> results =
                collaboratorRepository.search("Java");

        assertThat(results)
                .extracting(Collaborator::getAdIdentifier)
                .doesNotContain(collaborator.getAdIdentifier());
    }

    @Test
    void shouldFindCollaboratorBySolicitableTagAndAgency() {
        Collaborator matching = createSearchCollaborator(
                "Jean",
                "Dupont",
                "NIORT",
                "Backend developer",
                List.of(new Tag("SOLICITABLE", "Java"))
        );

        Collaborator wrongAgency = createSearchCollaborator(
                "Marie",
                "Martin",
                "NANTES",
                "Backend developer",
                List.of(new Tag("SOLICITABLE", "Java"))
        );

        List<Collaborator> results =
                collaboratorRepository.search("Java NIORT");

        assertThat(results)
                .extracting(Collaborator::getAdIdentifier)
                .contains(matching.getAdIdentifier())
                .doesNotContain(wrongAgency.getAdIdentifier());
    }

    @Test
    void shouldFindCollaboratorByNameAndAgency() {
        Collaborator matching = createSearchCollaborator(
                "Jean",
                "Dupont",
                "NIORT",
                "Backend developer",
                List.of()
        );

        Collaborator wrongAgency = createSearchCollaborator(
                "Jean",
                "Martin",
                "NANTES",
                "Backend developer",
                List.of()
        );

        List<Collaborator> results =
                collaboratorRepository.search("Jean NIORT");

        assertThat(results)
                .extracting(Collaborator::getAdIdentifier)
                .contains(matching.getAdIdentifier())
                .doesNotContain(wrongAgency.getAdIdentifier());
    }

    @Test
    void shouldFindCollaboratorByProfessionTag() {
        Collaborator collaborator = createSearchCollaborator(
                "Jean",
                "Dupont",
                "NIORT",
                "Software developer",
                List.of(new Tag("profession", "Backend Developer"))
        );

        List<Collaborator> results =
                collaboratorRepository.search("Backend");

        assertThat(results)
                .extracting(Collaborator::getAdIdentifier)
                .contains(collaborator.getAdIdentifier());
    }

    @Test
    void shouldFindCollaboratorByClientTag() {
        Collaborator collaborator = createSearchCollaborator(
                "Marie",
                "Martin",
                "NANTES",
                "Software developer",
                List.of(new Tag("client", "Airbus"))
        );

        List<Collaborator> results =
                collaboratorRepository.search("Airbus");

        assertThat(results)
                .extracting(Collaborator::getAdIdentifier)
                .contains(collaborator.getAdIdentifier());
    }

    @Test
    void shouldFindCollaboratorByMissionTag() {
        Collaborator collaborator = createSearchCollaborator(
                "Paul",
                "Bernard",
                "NIORT",
                "Java developer",
                List.of(new Tag("mission", "Digital Transformation"))
        );

        List<Collaborator> results =
                collaboratorRepository.search("Digital");

        assertThat(results)
                .extracting(Collaborator::getAdIdentifier)
                .contains(collaborator.getAdIdentifier());
    }

    @Test
    void shouldOnlyReturnSolicitableCollaboratorsForSubjectSearch() {
        Collaborator solicitable = createSearchCollaborator(
                "Jean",
                "Dupont",
                "NIORT",
                "Software developer",
                List.of(new Tag("SOLICITABLE", "Java"))
        );

        Collaborator expertiseOnly = createSearchCollaborator(
                "Marie",
                "Martin",
                "NANTES",
                "Software developer",
                List.of(new Tag("EXPERTISE", "Java"))
        );

        List<Collaborator> results =
                collaboratorRepository.search("Java");

        assertThat(results)
                .extracting(Collaborator::getAdIdentifier)
                .contains(solicitable.getAdIdentifier())
                .doesNotContain(expertiseOnly.getAdIdentifier());
    }
}