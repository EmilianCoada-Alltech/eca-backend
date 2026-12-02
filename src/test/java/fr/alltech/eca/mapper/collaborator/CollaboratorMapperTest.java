package fr.alltech.eca.mapper.collaborator;

import fr.alltech.eca.dto.collaborator.directory.CollaboratorDirectoryResponse;
import fr.alltech.eca.dto.collaborator.profile.CollaboratorPersonalProfileResponse;
import fr.alltech.eca.dto.collaborator.tool.CollaboratorToolResponse;
import fr.alltech.eca.model.collaborator.Collaborator;
import fr.alltech.eca.model.collaborator.Tag;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitaires du mapper des collaborateurs.
 *
 * <p>Vérifie la conversion des données d'un collaborateur vers les DTO de son
 * profil personnel et de l'annuaire, notamment la gestion des tags et des outils.</p>
 */
class CollaboratorMapperTest {

    private CollaboratorMapper collaboratorMapper;

    /**
     * Initialise une nouvelle instance du mapper avant chaque test.
     */
    @BeforeEach
    void setUp() {
        collaboratorMapper = new CollaboratorMapper();
    }

    /**
     * Vérifie la conversion complète d'un collaborateur vers son profil personnel.
     *
     * <p>Le test contrôle les informations d'identité, les données du profil,
     * les tags et la liste combinée des outils officiels et personnels.</p>
     */
    @Test
    void shouldMapCollaboratorProfileCorrectly() {
        // Préparation d'un collaborateur avec ses informations de profil et ses tags.
        Collaborator collaborator = new Collaborator(
                "user123",
                "John",
                "Doe",
                "john.doe@alltech.fr",
                "NIORT"
        );

        collaborator.setPresentation("Java developer");
        collaborator.setPhotoUrl("https://example.com/photo.jpg");
        collaborator.setOnboardingCompleted(true);

        collaborator.setTags(List.of(
                new Tag("profession", "Developer"),
                new Tag("competence", "Java")
        ));

        // Préparation d'une liste contenant deux outils officiels et un outil personnel.
        List<CollaboratorToolResponse> tools = List.of(
                new CollaboratorToolResponse(
                        "OFFICIAL",
                        "teams",
                        "Microsoft Teams",
                        "Communication and collaboration platform",
                        "https://teams.microsoft.com",
                        true,
                        0
                ),
                new CollaboratorToolResponse(
                        "OFFICIAL",
                        "moocit",
                        "MOOCit",
                        "Online learning platform",
                        "https://moocit.example.com",
                        false,
                        1
                ),
                new CollaboratorToolResponse(
                        "PERSONAL",
                        null,
                        "My Tool",
                        "Personal development tool",
                        "https://example.com/tool",
                        true,
                        0
                )
        );

        // Conversion du collaborateur en DTO de profil personnel.
        CollaboratorPersonalProfileResponse response =
                collaboratorMapper.toPersonalProfileResponse(collaborator, tools);

        // Vérification des informations d'identité et du profil.
        assertEquals("user123", response.adIdentifier());
        assertEquals("John", response.firstName());
        assertEquals("Doe", response.lastName());
        assertEquals("john.doe@alltech.fr", response.email());
        assertEquals("NIORT", response.agencyCode());
        assertEquals("Java developer", response.presentation());
        assertEquals("https://example.com/photo.jpg", response.photoUrl());
        assertTrue(response.onboardingCompleted());

        // Vérification de la présence et du contenu des tags.
        assertEquals(2, response.tags().size());
        assertEquals("profession", response.tags().get(0).type());
        assertEquals("Developer", response.tags().get(0).value());
        assertEquals("competence", response.tags().get(1).type());
        assertEquals("Java", response.tags().get(1).value());

        // Vérification de la liste combinée des outils.
        assertEquals(3, response.tools().size());

        // Vérification d'un outil officiel visible dans le profil.
        CollaboratorToolResponse teams = response.tools().get(0);
        assertEquals("OFFICIAL", teams.type());
        assertEquals("teams", teams.toolId());
        assertEquals("Microsoft Teams", teams.name());
        assertEquals("Communication and collaboration platform", teams.description());
        assertEquals("https://teams.microsoft.com", teams.url());
        assertTrue(teams.visible());
        assertEquals(0, teams.position());

        // Un outil officiel masqué reste présent dans le profil personnel du collaborateur.
        CollaboratorToolResponse moocit = response.tools().get(1);
        assertEquals("OFFICIAL", moocit.type());
        assertEquals("moocit", moocit.toolId());
        assertFalse(moocit.visible());
        assertEquals(1, moocit.position());

        // Vérification d'un outil personnel, qui ne possède pas d'identifiant d'outil officiel.
        CollaboratorToolResponse personalTool = response.tools().get(2);
        assertEquals("PERSONAL", personalTool.type());
        assertNull(personalTool.toolId());
        assertEquals("My Tool", personalTool.name());
        assertEquals("Personal development tool", personalTool.description());
        assertEquals("https://example.com/tool", personalTool.url());
        assertTrue(personalTool.visible());
        assertEquals(0, personalTool.position());
    }

    /**
     * Vérifie que les listes de tags et d'outils sont initialisées lorsqu'aucune
     * donnée embarquée n'est présente sur le collaborateur.
     *
     * <p>Les listes retournées doivent être non nulles et vides.</p>
     */
    @Test
    void shouldReturnEmptyListsWhenCollaboratorHasNoEmbeddedData() {
        // Préparation d'un collaborateur sans tags ni autres données embarquées.
        Collaborator collaborator = new Collaborator(
                "user123",
                "John",
                "Doe",
                "john.doe@alltech.fr",
                "NIORT"
        );

        // Conversion avec une liste d'outils vide.
        CollaboratorPersonalProfileResponse response =
                collaboratorMapper.toPersonalProfileResponse(collaborator, List.of());

        // Vérification que les listes sont initialisées et ne sont pas nulles.
        assertNotNull(response.tags());
        assertNotNull(response.tools());

        assertTrue(response.tags().isEmpty());
        assertTrue(response.tools().isEmpty());
    }

    /**
     * Vérifie que le profil personnel contient une liste d'outils vide lorsqu'aucun
     * outil n'est fourni au mapper.
     */
    @Test
    void shouldReturnEmptyToolsWhenNoToolsAreProvided() {
        // Préparation d'un collaborateur sans données d'outils.
        Collaborator collaborator = new Collaborator(
                "user123",
                "John",
                "Doe",
                "john.doe@alltech.fr",
                "NIORT"
        );

        // Conversion avec une liste d'outils vide.
        CollaboratorPersonalProfileResponse response =
                collaboratorMapper.toPersonalProfileResponse(collaborator, List.of());

        assertTrue(response.tools().isEmpty());
    }

    /**
     * Vérifie que le mapper conserve l'ordre des outils ainsi que leur visibilité.
     *
     * <p>Un outil masqué doit rester présent dans la liste et conserver sa position.</p>
     */
    @Test
    void shouldPreserveToolOrderAndVisibility() {
        Collaborator collaborator = new Collaborator(
                "user123",
                "John",
                "Doe",
                "john.doe@alltech.fr",
                "NIORT"
        );

        List<CollaboratorToolResponse> tools = List.of(
                new CollaboratorToolResponse(
                        "PERSONAL", null, "Personal Tool",
                        "Description", "https://example.com", false, 2
                ),
                new CollaboratorToolResponse(
                        "OFFICIAL", "teams", "Microsoft Teams",
                        "Communication platform", "https://teams.microsoft.com", true, 0
                )
        );

        CollaboratorPersonalProfileResponse response =
                collaboratorMapper.toPersonalProfileResponse(collaborator, tools);

        assertEquals(2, response.tools().size());

        // Le premier outil conserve son type, sa visibilité et sa position.
        assertEquals("PERSONAL", response.tools().get(0).type());
        assertFalse(response.tools().get(0).visible());
        assertEquals(2, response.tools().get(0).position());

        // Le second outil conserve son type et son identifiant.
        assertEquals("OFFICIAL", response.tools().get(1).type());
        assertEquals("teams", response.tools().get(1).toolId());
    }

    /**
     * Vérifie que la liste d'outils retournée dans le profil n'est pas modifiable.
     *
     * <p>Toute tentative d'ajout d'un élément doit provoquer une
     * {@link UnsupportedOperationException}.</p>
     */
    @Test
    void shouldReturnImmutableToolsList() {
        Collaborator collaborator = new Collaborator(
                "user123",
                "John",
                "Doe",
                "john.doe@alltech.fr",
                "NIORT"
        );

        List<CollaboratorToolResponse> tools = List.of();

        CollaboratorPersonalProfileResponse response =
                collaboratorMapper.toPersonalProfileResponse(collaborator, tools);

        assertThrows(
                UnsupportedOperationException.class,
                () -> response.tools().add(
                        new CollaboratorToolResponse(
                                "PERSONAL", null, "Tool",
                                "Description", "https://example.com", true, 0
                        )
                )
        );
    }

    /**
     * Vérifie la conversion d'un collaborateur vers le DTO utilisé dans l'annuaire.
     *
     * <p>Le test contrôle notamment l'extraction des professions et des sujets
     * sur lesquels le collaborateur accepte d'être sollicité.</p>
     */
    @Test
    void shouldMapCollaboratorToDirectoryResponse() {
        // Préparation d'un collaborateur avec plusieurs catégories de tags.
        Collaborator collaborator = new Collaborator(
                "user123",
                "John",
                "Doe",
                "john.doe@alltech.fr",
                "NIORT"
        );

        collaborator.setPresentation("Java developer");
        collaborator.setPhotoUrl("https://example.com/photo.jpg");

        collaborator.setTags(List.of(
                new Tag("profession", "Backend Developer"),
                new Tag("SOLICITABLE", "Java"),
                new Tag("SOLICITABLE", "Spring Boot"),
                new Tag("EXPERTISE", "Docker"),
                new Tag("client", "Airbus")
        ));

        // Conversion du collaborateur en DTO d'annuaire.
        CollaboratorDirectoryResponse response =
                collaboratorMapper.toDirectoryResponse(collaborator);

        // Vérification des informations d'identité et de profil exposées dans l'annuaire.
        assertEquals("user123", response.adIdentifier());
        assertEquals("John", response.firstName());
        assertEquals("Doe", response.lastName());
        assertEquals("NIORT", response.agencyCode());
        assertEquals("Java developer", response.presentation());
        assertEquals("https://example.com/photo.jpg", response.photoUrl());

        // Seuls les tags de type profession sont repris dans la liste des professions.
        assertEquals(
                List.of("Backend Developer"),
                response.professions()
        );

        // Seuls les tags de type SOLICITABLE sont repris dans les sujets de sollicitation.
        assertEquals(
                List.of("Java", "Spring Boot"),
                response.solicitableTags()
        );
    }

    /**
     * Vérifie que les listes de professions et de sujets de sollicitation sont
     * initialisées lorsqu'un collaborateur ne possède aucun tag.
     */
    @Test
    void shouldReturnEmptyDirectoryListsWhenCollaboratorHasNoTags() {
        // Préparation d'un collaborateur sans tags.
        Collaborator collaborator = new Collaborator(
                "user123",
                "John",
                "Doe",
                "john.doe@alltech.fr",
                "NIORT"
        );

        // Conversion du collaborateur en DTO d'annuaire.
        CollaboratorDirectoryResponse response =
                collaboratorMapper.toDirectoryResponse(collaborator);

        // Les listes doivent être non nulles, même en l'absence de tags correspondants.
        assertNotNull(response.professions());
        assertNotNull(response.solicitableTags());

        assertTrue(response.professions().isEmpty());
        assertTrue(response.solicitableTags().isEmpty());
    }
}