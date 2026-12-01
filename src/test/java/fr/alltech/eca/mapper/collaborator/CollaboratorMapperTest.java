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

class CollaboratorMapperTest {

    private CollaboratorMapper collaboratorMapper;

    @BeforeEach
    void setUp() {
        collaboratorMapper = new CollaboratorMapper();
    }

    @Test
    void shouldMapCollaboratorProfileCorrectly() {
        // Arrange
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

        // Act
        CollaboratorPersonalProfileResponse response =
                collaboratorMapper.toPersonalProfileResponse(collaborator, tools);

        // Assert - identity and profile
        assertEquals("user123", response.adIdentifier());
        assertEquals("John", response.firstName());
        assertEquals("Doe", response.lastName());
        assertEquals("john.doe@alltech.fr", response.email());
        assertEquals("NIORT", response.agencyCode());
        assertEquals("Java developer", response.presentation());
        assertEquals("https://example.com/photo.jpg", response.photoUrl());
        assertTrue(response.onboardingCompleted());

        // Assert - tags
        assertEquals(2, response.tags().size());
        assertEquals("profession", response.tags().get(0).type());
        assertEquals("Developer", response.tags().get(0).value());
        assertEquals("competence", response.tags().get(1).type());
        assertEquals("Java", response.tags().get(1).value());

        // Assert - merged tools
        assertEquals(3, response.tools().size());

        // Official tool
        CollaboratorToolResponse teams = response.tools().get(0);
        assertEquals("OFFICIAL", teams.type());
        assertEquals("teams", teams.toolId());
        assertEquals("Microsoft Teams", teams.name());
        assertEquals("Communication and collaboration platform", teams.description());
        assertEquals("https://teams.microsoft.com", teams.url());
        assertTrue(teams.visible());
        assertEquals(0, teams.position());

        // Hidden official tool (still present in own profile)
        CollaboratorToolResponse moocit = response.tools().get(1);
        assertEquals("OFFICIAL", moocit.type());
        assertEquals("moocit", moocit.toolId());
        assertFalse(moocit.visible());
        assertEquals(1, moocit.position());

        // Personal tool
        CollaboratorToolResponse personalTool = response.tools().get(2);
        assertEquals("PERSONAL", personalTool.type());
        assertNull(personalTool.toolId());
        assertEquals("My Tool", personalTool.name());
        assertEquals("Personal development tool", personalTool.description());
        assertEquals("https://example.com/tool", personalTool.url());
        assertTrue(personalTool.visible());
        assertEquals(0, personalTool.position());
    }

    @Test
    void shouldReturnEmptyListsWhenCollaboratorHasNoEmbeddedData() {
        // Arrange
        Collaborator collaborator = new Collaborator(
                "user123",
                "John",
                "Doe",
                "john.doe@alltech.fr",
                "NIORT"
        );

        // Act
        CollaboratorPersonalProfileResponse response =
                collaboratorMapper.toPersonalProfileResponse(collaborator, List.of());

        // Assert
        assertNotNull(response.tags());
        assertNotNull(response.tools());

        assertTrue(response.tags().isEmpty());
        assertTrue(response.tools().isEmpty());
    }

    @Test
    void shouldReturnEmptyToolsWhenNoToolsAreProvided() {
        // Arrange
        Collaborator collaborator = new Collaborator(
                "user123",
                "John",
                "Doe",
                "john.doe@alltech.fr",
                "NIORT"
        );

        // Act
        CollaboratorPersonalProfileResponse response =
                collaboratorMapper.toPersonalProfileResponse(collaborator, List.of());

        // Assert
        assertTrue(response.tools().isEmpty());
    }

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

        assertEquals("PERSONAL", response.tools().get(0).type());
        assertFalse(response.tools().get(0).visible());
        assertEquals(2, response.tools().get(0).position());

        assertEquals("OFFICIAL", response.tools().get(1).type());
        assertEquals("teams", response.tools().get(1).toolId());
    }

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

    @Test
    void shouldMapCollaboratorToDirectoryResponse() {
        // Arrange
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

        // Act
        CollaboratorDirectoryResponse response =
                collaboratorMapper.toDirectoryResponse(collaborator);

        // Assert - identity and profile
        assertEquals("user123", response.adIdentifier());
        assertEquals("John", response.firstName());
        assertEquals("Doe", response.lastName());
        assertEquals("NIORT", response.agencyCode());
        assertEquals("Java developer", response.presentation());
        assertEquals("https://example.com/photo.jpg", response.photoUrl());

        // Assert - professions
        assertEquals(
                List.of("Backend Developer"),
                response.professions()
        );

        // Assert - solicitable subjects
        assertEquals(
                List.of("Java", "Spring Boot"),
                response.solicitableTags()
        );
    }

    @Test
    void shouldReturnEmptyDirectoryListsWhenCollaboratorHasNoTags() {
        // Arrange
        Collaborator collaborator = new Collaborator(
                "user123",
                "John",
                "Doe",
                "john.doe@alltech.fr",
                "NIORT"
        );

        // Act
        CollaboratorDirectoryResponse response =
                collaboratorMapper.toDirectoryResponse(collaborator);

        // Assert
        assertNotNull(response.professions());
        assertNotNull(response.solicitableTags());

        assertTrue(response.professions().isEmpty());
        assertTrue(response.solicitableTags().isEmpty());
    }
}