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

/**
 * Tests d'intégration du repository {@link CollaboratorRepository}.
 * Vérifie les opérations de persistance et de recherche des collaborateurs
 * dans MongoDB, y compris les structures embarquées et les critères
 * utilisés pour la recherche dans l'annuaire.
 */
@DataMongoTest
class CollaboratorRepositoryTest {

    @Autowired
    private CollaboratorRepository collaboratorRepository;

    private String adIdentifier;

    private final List<String> createdSearchIds = new ArrayList<>();

    /**
     * Génère un identifiant unique pour le collaborateur utilisé
     * dans les tests de persistance.
     */
    @BeforeEach
    void setUp() {
        adIdentifier = "TEST-" + UUID.randomUUID();
    }

    /**
     * Supprime les collaborateurs créés pendant le test.
     * Les identifiants de recherche sont nettoyés séparément afin
     * de ne pas laisser de données susceptibles d'affecter les autres tests.
     */
    @AfterEach
    void tearDown() {
        collaboratorRepository.deleteById(adIdentifier);
        collaboratorRepository.deleteAllById(createdSearchIds);
        createdSearchIds.clear();
    }

    /**
     * Crée un collaborateur de référence avec les informations
     * nécessaires aux tests de persistance et de mise à jour.
     *
     * @return un collaborateur non encore enregistré dans MongoDB
     */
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

    /**
     * Crée et enregistre un collaborateur destiné aux tests de recherche.
     * Chaque collaborateur reçoit un identifiant unique, conservé pour
     * permettre son nettoyage après le test.
     *
     * @param firstName    prénom du collaborateur
     * @param lastName     nom du collaborateur
     * @param agencyCode   code de son agence
     * @param presentation présentation du collaborateur
     * @param tags         liste des tags associés au collaborateur
     * @return le collaborateur enregistré dans MongoDB
     */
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

    /**
     * Vérifie qu'un collaborateur peut être enregistré puis récupéré
     * à partir de son identifiant Active Directory.
     */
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

    /**
     * Vérifie que la recherche par identifiant retourne un résultat vide
     * lorsqu'aucun collaborateur ne correspond à cet identifiant.
     */
    @Test
    void shouldReturnEmptyWhenCollaboratorDoesNotExist() {
        assertThat(collaboratorRepository.findById(adIdentifier)).isEmpty();
    }

    /**
     * Vérifie que les modifications apportées à un collaborateur
     * sont bien enregistrées et retrouvées après une nouvelle lecture.
     */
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

    /**
     * Vérifie qu'un collaborateur peut être supprimé par son identifiant
     * et qu'il n'est ensuite plus présent dans la collection.
     */
    @Test
    void shouldDeleteCollaborator() {
        collaboratorRepository.save(createCollaborator());

        collaboratorRepository.deleteById(adIdentifier);

        assertThat(collaboratorRepository.findById(adIdentifier)).isEmpty();
    }

    /**
     * Vérifie que le repository permet de contrôler l'existence
     * d'un collaborateur à partir de son identifiant.
     */
    @Test
    void shouldCheckIfCollaboratorExists() {
        collaboratorRepository.save(createCollaborator());

        assertThat(collaboratorRepository.existsById(adIdentifier)).isTrue();
    }

    /**
     * Vérifie que les structures embarquées d'un collaborateur
     * (tags, préférences d'outils officiels et outils personnels)
     * sont correctement persistées et récupérées depuis MongoDB.
     */
    @Test
    void shouldPersistEmbeddedStructures() {
        Collaborator collaborator = createCollaborator();

        // Préparation d'un tag représentant une compétence.
        Tag tag = new Tag();
        tag.setType("competence");
        tag.setValue("Java");

        // Préparation d'une préférence pour un outil officiel.
        ToolPreference preference = new ToolPreference();
        preference.setToolId("TEAMS");
        preference.setVisible(true);
        preference.setPosition(0);

        // Préparation d'un outil personnel ajouté par le collaborateur.
        PersonalTool personalTool = new PersonalTool();
        personalTool.setName("Personal Dashboard");
        personalTool.setDescription("Project tracking dashboard");
        personalTool.setUrl("https://example.com/dashboard");
        personalTool.setId(UUID.randomUUID().toString());

        collaborator.setTags(List.of(tag));
        collaborator.setToolPreferences(List.of(preference));
        collaborator.setPersonalTools(List.of(personalTool));

        // Enregistrement du collaborateur et de ses structures embarquées.
        collaboratorRepository.save(collaborator);

        var result = collaboratorRepository.findById(adIdentifier);

        assertThat(result).isPresent();

        Collaborator saved = result.get();

        // Vérification de la persistance du tag et de ses propriétés.
        assertThat(saved.getTags())
                .hasSize(1)
                .first()
                .satisfies(savedTag -> {
                    assertThat(savedTag.getType()).isEqualTo("competence");
                    assertThat(savedTag.getValue()).isEqualTo("Java");
                });

        // Vérification de la préférence d'outil officiel.
        assertThat(saved.getToolPreferences())
                .hasSize(1)
                .first()
                .satisfies(savedPreference -> {
                    assertThat(savedPreference.getToolId()).isEqualTo("TEAMS");
                    assertThat(savedPreference.isVisible()).isTrue();
                    assertThat(savedPreference.getPosition()).isZero();
                });

        // Vérification des informations de l'outil personnel.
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

    /**
     * Vérifie que la recherche retrouve un collaborateur à partir
     * de son prénom.
     */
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

    /**
     * Vérifie que la recherche retrouve un collaborateur à partir
     * de son nom de famille.
     */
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

    /**
     * Vérifie que la recherche retrouve un collaborateur à partir
     * du code de son agence.
     */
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

    /**
     * Vérifie que le contenu de la présentation n'est pas utilisé
     * comme critère de recherche par le repository.
     */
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

    /**
     * Vérifie que la recherche peut retrouver un collaborateur
     * à partir de la valeur d'un de ses tags.
     */
    @Test
    void shouldFindCollaboratorByTagValue() {
        Collaborator collaborator = createSearchCollaborator(
                "Jean",
                "Dupont",
                "NIORT",
                "Backend developer",
                List.of(new Tag("solicitable", "Java"))
        );

        List<Collaborator> results =
                collaboratorRepository.search("Java");

        assertThat(results)
                .extracting(Collaborator::getAdIdentifier)
                .contains(collaborator.getAdIdentifier());
    }

    /**
     * Vérifie que la recherche ne distingue pas les majuscules
     * et les minuscules dans les termes recherchés.
     */
    @Test
    void shouldSearchWithoutCaseSensitivity() {
        Collaborator collaborator = createSearchCollaborator(
                "Jean",
                "Dupont",
                "NIORT",
                "Backend developer",
                List.of(new Tag("solicitable", "Java"))
        );

        List<Collaborator> results =
                collaboratorRepository.search("java");

        assertThat(results)
                .extracting(Collaborator::getAdIdentifier)
                .contains(collaborator.getAdIdentifier());
    }

    /**
     * Vérifie qu'une recherche vide retourne l'ensemble des collaborateurs
     * enregistrés dans le périmètre de recherche du repository.
     */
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

    /**
     * Vérifie que les résultats de recherche sont retournés
     * dans l'ordre alphabétique attendu.
     */
    @Test
    void shouldReturnCollaboratorsInAlphabeticalOrder() {
        // Les collaborateurs sont volontairement créés dans un ordre
        // différent de celui attendu dans les résultats.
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

        // Vérifie l'ordre exact des collaborateurs retournés.
        assertThat(results)
                .extracting(Collaborator::getAdIdentifier)
                .containsExactly(
                        first.getAdIdentifier(),
                        fourth.getAdIdentifier(),
                        second.getAdIdentifier(),
                        third.getAdIdentifier()
                );
    }

    /**
     * Vérifie que la recherche par sujet retrouve un collaborateur
     * possédant un tag de type « solicitable » correspondant au terme.
     */
    @Test
    void shouldFindCollaboratorWithSolicitableTag() {
        Collaborator collaborator = createSearchCollaborator(
                "Jean",
                "Dupont",
                "NIORT",
                "Backend developer",
                List.of(new Tag("solicitable", "Java"))
        );

        List<Collaborator> results =
                collaboratorRepository.search("Java");

        assertThat(results)
                .extracting(Collaborator::getAdIdentifier)
                .contains(collaborator.getAdIdentifier());
    }

    /**
     * Vérifie qu'un tag de type « EXPERTISE » ne suffit pas à faire
     * apparaître un collaborateur dans une recherche par sujet.
     */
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

    /**
     * Vérifie qu'une recherche combinant un sujet et un code d'agence
     * ne retourne que les collaborateurs correspondant aux deux critères.
     */
    @Test
    void shouldFindCollaboratorBySolicitableTagAndAgency() {
        Collaborator matching = createSearchCollaborator(
                "Jean",
                "Dupont",
                "NIORT",
                "Backend developer",
                List.of(new Tag("solicitable", "Java"))
        );

        Collaborator wrongAgency = createSearchCollaborator(
                "Marie",
                "Martin",
                "NANTES",
                "Backend developer",
                List.of(new Tag("solicitable", "Java"))
        );

        List<Collaborator> results =
                collaboratorRepository.search("Java NIORT");

        assertThat(results)
                .extracting(Collaborator::getAdIdentifier)
                .contains(matching.getAdIdentifier())
                .doesNotContain(wrongAgency.getAdIdentifier());
    }

    /**
     * Vérifie qu'une recherche combinant un nom et un code d'agence
     * exclut les collaborateurs qui ne correspondent pas aux deux critères.
     */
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

    /**
     * Vérifie que la recherche retrouve un collaborateur à partir
     * de la valeur de son tag de type « profession ».
     */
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

    /**
     * Vérifie que la recherche retrouve un collaborateur à partir
     * de la valeur de son tag de type « client ».
     */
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

    /**
     * Vérifie que la recherche retrouve un collaborateur à partir
     * de la valeur de son tag de type « mission ».
     */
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

    /**
     * Vérifie qu'une recherche par sujet retourne uniquement les
     * collaborateurs possédant un tag « solicitable » correspondant,
     * et exclut ceux qui possèdent uniquement un tag « EXPERTISE ».
     */
    @Test
    void shouldOnlyReturnSolicitableCollaboratorsForSubjectSearch() {
        Collaborator solicitable = createSearchCollaborator(
                "Jean",
                "Dupont",
                "NIORT",
                "Software developer",
                List.of(new Tag("solicitable", "Java"))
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