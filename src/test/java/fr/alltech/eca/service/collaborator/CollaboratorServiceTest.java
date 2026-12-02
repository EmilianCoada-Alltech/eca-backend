package fr.alltech.eca.service.collaborator;

import fr.alltech.eca.dto.collaborator.directory.CollaboratorDirectoryResponse;
import fr.alltech.eca.dto.collaborator.profile.CollaboratorPersonalProfileResponse;
import fr.alltech.eca.dto.collaborator.profile.CollaboratorProfileUpdateRequest;
import fr.alltech.eca.dto.collaborator.profile.TagUpdateRequest;
import fr.alltech.eca.dto.collaborator.tool.CollaboratorToolResponse;
import fr.alltech.eca.dto.collaborator.tool.PersonalToolUpdateRequest;
import fr.alltech.eca.dto.collaborator.tool.ToolPreferenceUpdateRequest;
import fr.alltech.eca.dto.tool.PersonalToolCreateRequest;
import fr.alltech.eca.exception.CollaboratorNotFoundException;
import fr.alltech.eca.mapper.collaborator.CollaboratorMapper;
import fr.alltech.eca.model.collaborator.Collaborator;
import fr.alltech.eca.model.collaborator.PersonalTool;
import fr.alltech.eca.model.collaborator.Tag;
import fr.alltech.eca.model.collaborator.ToolPreference;
import fr.alltech.eca.model.tool.Tool;
import fr.alltech.eca.repository.collaborator.CollaboratorRepository;
import fr.alltech.eca.repository.tool.ToolRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.databind.node.JsonNodeFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Tests unitaires du service {@link CollaboratorService}.
 * Vérifie la récupération et la mise à jour des profils collaborateurs,
 * la recherche dans l'annuaire ainsi que la gestion des outils officiels,
 * des outils personnels et des tags.
 * <p>
 * Les dépendances sont simulées avec Mockito afin de tester
 * le comportement du service indépendamment de MongoDB.
 */
@ExtendWith(MockitoExtension.class)
class CollaboratorServiceTest {

    @Mock
    private CollaboratorRepository collaboratorRepository;

    @Mock
    private ToolRepository toolRepository;

    @Mock
    private CollaboratorMapper collaboratorMapper;

    @InjectMocks
    private CollaboratorService collaboratorService;

    /**
     * Vérifie que le service retourne le collaborateur
     * lorsque son identifiant Active Directory existe.
     */
    @Test
    void shouldReturnCollaboratorWhenFound() {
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

        Collaborator result =
                collaboratorService.getCollaboratorById(adIdentifier);

        assertNotNull(result);
        assertEquals(adIdentifier, result.getAdIdentifier());
        assertEquals("John", result.getFirstName());

        verify(collaboratorRepository).findById(adIdentifier);
        verifyNoInteractions(toolRepository, collaboratorMapper);
    }

    /**
     * Vérifie que le service lève une {@link CollaboratorNotFoundException}
     * lorsqu'aucun collaborateur ne correspond à l'identifiant fourni.
     */
    @Test
    void shouldThrowExceptionWhenCollaboratorNotFound() {
        String adIdentifier = "unknown";

        when(collaboratorRepository.findById(adIdentifier))
                .thenReturn(Optional.empty());

        assertThrows(
                CollaboratorNotFoundException.class,
                () -> collaboratorService.getCollaboratorById(adIdentifier)
        );

        verify(collaboratorRepository).findById(adIdentifier);
        verifyNoInteractions(toolRepository, collaboratorMapper);
    }

    /**
     * Vérifie la récupération du profil personnel d'un collaborateur,
     * notamment la construction de la liste de ses outils officiels
     * et la délégation de sa conversion au mapper.
     */
    @Test
    void shouldReturnCollaboratorProfileWhenFound() {
        String adIdentifier = "user123";

        Collaborator collaborator = new Collaborator(
                adIdentifier,
                "John",
                "Doe",
                "john.doe@alltech.fr",
                "NIORT"
        );

        Tool teams = new Tool(
                "teams",
                "Microsoft Teams",
                "Communication platform",
                "https://teams.microsoft.com"
        );

        List<Tool> officialTools = List.of(teams);

        List<CollaboratorToolResponse> expectedTools = List.of(
                new CollaboratorToolResponse(
                        "OFFICIAL",
                        "teams",
                        "Microsoft Teams",
                        "Communication platform",
                        "https://teams.microsoft.com",
                        true,
                        0
                )
        );

        CollaboratorPersonalProfileResponse expectedResponse =
                new CollaboratorPersonalProfileResponse(
                        adIdentifier,
                        "John",
                        "Doe",
                        "john.doe@alltech.fr",
                        "NIORT",
                        null,
                        null,
                        false,
                        List.of(),
                        expectedTools
                );

        when(collaboratorRepository.findById(adIdentifier))
                .thenReturn(Optional.of(collaborator));

        when(toolRepository.findAll())
                .thenReturn(officialTools);

        when(collaboratorMapper.toPersonalProfileResponse(collaborator, expectedTools))
                .thenReturn(expectedResponse);

        CollaboratorPersonalProfileResponse result =
                collaboratorService.getCollaboratorPersonalProfile(adIdentifier);

        assertNotNull(result);
        assertEquals(expectedResponse, result);

        // Vérifie la présence de l'outil officiel et ses paramètres par défaut.
        assertEquals(1, result.tools().size());
        assertEquals("teams", result.tools().get(0).toolId());
        assertTrue(result.tools().get(0).visible());
        assertEquals(0, result.tools().get(0).position());

        verify(collaboratorRepository).findById(adIdentifier);
        verify(toolRepository).findAll();
        verify(collaboratorMapper).toPersonalProfileResponse(collaborator, expectedTools);
    }

    /**
     * Vérifie qu'une exception est levée lorsque le collaborateur
     * demandé ne possède pas de profil personnel récupérable.
     */
    @Test
    void shouldThrowExceptionWhenProfileCollaboratorNotFound() {
        String adIdentifier = "unknown";

        when(collaboratorRepository.findById(adIdentifier))
                .thenReturn(Optional.empty());

        assertThrows(
                CollaboratorNotFoundException.class,
                () -> collaboratorService.getCollaboratorPersonalProfile(adIdentifier)
        );

        verify(collaboratorRepository).findById(adIdentifier);
        verifyNoInteractions(toolRepository, collaboratorMapper);
    }

    /**
     * Vérifie que les préférences existantes d'un collaborateur
     * sont appliquées aux outils officiels lors de la construction
     * de son profil personnel.
     * <p>
     * Les outils sans préférence explicite conservent leurs valeurs par défaut.
     */
    @Test
    void shouldApplyExistingToolPreferences() {
        String adIdentifier = "user123";

        Collaborator collaborator = new Collaborator(
                adIdentifier, "John", "Doe",
                "john.doe@alltech.fr", "NIORT"
        );

        collaborator.setToolPreferences(List.of(
                new ToolPreference("teams", false, 3)
        ));

        Tool teams = new Tool(
                "teams", "Microsoft Teams",
                "Communication platform", "https://teams.microsoft.com"
        );

        Tool moocit = new Tool(
                "moocit", "MOOCit",
                "Learning platform", "https://moocit.example.com"
        );

        when(collaboratorRepository.findById(adIdentifier))
                .thenReturn(Optional.of(collaborator));

        when(toolRepository.findAll())
                .thenReturn(List.of(teams, moocit));

        // Vérifie les préférences appliquées à chaque outil avant le mapping du profil.
        doAnswer(invocation -> {
            List<CollaboratorToolResponse> tools = invocation.getArgument(1);

            assertEquals(2, tools.size());

            // MOOCit : outil visible par défaut, placé en première position.
            CollaboratorToolResponse moocitResponse = tools.get(0);
            assertEquals("moocit", moocitResponse.toolId());
            assertTrue(moocitResponse.visible());
            assertEquals(0, moocitResponse.position());

            // Teams : masqué conformément à la préférence enregistrée.
            CollaboratorToolResponse teamsResponse = tools.get(1);
            assertEquals("teams", teamsResponse.toolId());
            assertFalse(teamsResponse.visible());
            assertEquals(3, teamsResponse.position());

            return null;
        }).when(collaboratorMapper)
                .toPersonalProfileResponse(eq(collaborator), anyList());

        collaboratorService.getCollaboratorPersonalProfile(adIdentifier);

        verify(collaboratorMapper).toPersonalProfileResponse(eq(collaborator), anyList());
    }

    /**
     * Vérifie que les outils personnels du collaborateur sont inclus
     * dans la liste fusionnée des outils de son profil personnel,
     * avec leurs informations et leurs paramètres de visibilité.
     */
    @Test
    void shouldIncludePersonalToolsInMergedResponse() {
        String adIdentifier = "user123";

        Collaborator collaborator = new Collaborator(
                adIdentifier, "John", "Doe",
                "john.doe@alltech.fr", "NIORT"
        );

        collaborator.setPersonalTools(List.of(
                new PersonalTool(
                        "1",
                        "My Tool",
                        "Personal development tool",
                        "https://example.com/tool",
                        true,
                        2
                )
        ));

        when(collaboratorRepository.findById(adIdentifier))
                .thenReturn(Optional.of(collaborator));

        when(toolRepository.findAll()).thenReturn(List.of());

        // Vérifie que l'outil personnel est transmis au mapper avec toutes ses propriétés.
        doAnswer(invocation -> {
            List<CollaboratorToolResponse> tools = invocation.getArgument(1);

            assertEquals(1, tools.size());

            CollaboratorToolResponse personalTool = tools.get(0);

            assertEquals("PERSONAL", personalTool.type());
            assertEquals("1", personalTool.toolId());
            assertEquals("My Tool", personalTool.name());
            assertEquals("Personal development tool", personalTool.description());
            assertEquals("https://example.com/tool", personalTool.url());
            assertTrue(personalTool.visible());
            assertEquals(2, personalTool.position());

            return null;
        }).when(collaboratorMapper)
                .toPersonalProfileResponse(eq(collaborator), anyList());

        collaboratorService.getCollaboratorPersonalProfile(adIdentifier);

        verify(collaboratorMapper).toPersonalProfileResponse(eq(collaborator), anyList());
    }

    /**
     * Vérifie que les préférences associées à des outils absents
     * du catalogue officiel sont ignorées lors de la construction
     * de la liste fusionnée.
     */
    @Test
    void shouldIgnorePreferencesForToolsMissingFromCatalogue() {
        String adIdentifier = "user123";

        Collaborator collaborator = new Collaborator(
                adIdentifier, "John", "Doe",
                "john.doe@alltech.fr", "NIORT"
        );

        collaborator.setToolPreferences(List.of(
                new ToolPreference("deleted-tool", true, 1)
        ));

        Tool teams = new Tool(
                "teams", "Microsoft Teams",
                "Communication platform", "https://teams.microsoft.com"
        );

        when(collaboratorRepository.findById(adIdentifier))
                .thenReturn(Optional.of(collaborator));

        when(toolRepository.findAll()).thenReturn(List.of(teams));

        // Vérifie que seule la référence encore présente dans le catalogue est retenue.
        doAnswer(invocation -> {
            List<CollaboratorToolResponse> tools = invocation.getArgument(1);

            assertEquals(1, tools.size());
            assertEquals("teams", tools.get(0).toolId());

            assertFalse(tools.stream()
                    .anyMatch(tool -> "deleted-tool".equals(tool.toolId())));

            return null;
        }).when(collaboratorMapper)
                .toPersonalProfileResponse(eq(collaborator), anyList());

        collaboratorService.getCollaboratorPersonalProfile(adIdentifier);

        verify(collaboratorMapper).toPersonalProfileResponse(eq(collaborator), anyList());
    }

    /**
     * Vérifie que le profil public ne contient que les outils officiels
     * visibles : ceux explicitement rendus visibles par le collaborateur
     * ainsi que les outils visibles par défaut.
     */
    @Test
    void shouldReturnPublicProfileWithOnlyVisibleOfficialTools() {
        String adIdentifier = "user123";

        Collaborator collaborator = new Collaborator();
        collaborator.setAdIdentifier(adIdentifier);
        collaborator.setToolPreferences(List.of(
                new ToolPreference("TEAMS", true, 1),
                new ToolPreference("ELEVO", false, 2)
        ));

        Tool teams = new Tool("TEAMS", "Microsoft Teams", "Collaboration", "https://teams.microsoft.com");
        Tool elevo = new Tool("ELEVO", "Elevo", "HR platform", "https://elevo.example.com");
        Tool moocit = new Tool("MOOCIT", "MOOCit", "Learning platform", "https://moocit.example.com");

        when(collaboratorRepository.findById(adIdentifier))
                .thenReturn(Optional.of(collaborator));
        when(toolRepository.findAll())
                .thenReturn(List.of(teams, elevo, moocit));

        // Vérifie que l'outil masqué est exclu et que les outils visibles sont conservés.
        doAnswer(invocation -> {
            List<CollaboratorToolResponse> tools = invocation.getArgument(1);

            assertEquals(2, tools.size());

            assertTrue(tools.stream().anyMatch(tool -> tool.toolId().equals("TEAMS")));
            assertTrue(tools.stream().anyMatch(tool -> tool.toolId().equals("MOOCIT")));
            assertFalse(tools.stream().anyMatch(tool -> tool.toolId().equals("ELEVO")));

            return null;
        }).when(collaboratorMapper).toPublicProfileResponse(eq(collaborator), anyList());

        collaboratorService.getCollaboratorPublicProfile(adIdentifier);

        verify(collaboratorMapper).toPublicProfileResponse(eq(collaborator), anyList());
    }

    /**
     * Vérifie que le profil public ne contient que les outils personnels
     * dont la propriété de visibilité est activée.
     */
    @Test
    void shouldReturnPublicProfileWithOnlyVisiblePersonalTools() {
        String adIdentifier = "user123";

        Collaborator collaborator = new Collaborator();
        collaborator.setAdIdentifier(adIdentifier);
        collaborator.setPersonalTools(List.of(
                new PersonalTool(
                        "1",
                        "My visible tool",
                        "Visible description",
                        "https://visible.example.com",
                        true,
                        1
                ),
                new PersonalTool(
                        "2",
                        "My hidden tool",
                        "Hidden description",
                        "https://hidden.example.com",
                        false,
                        2
                )
        ));

        when(collaboratorRepository.findById(adIdentifier))
                .thenReturn(Optional.of(collaborator));
        when(toolRepository.findAll()).thenReturn(List.of());

        // Vérifie que seul l'outil personnel visible est transmis au mapper.
        doAnswer(invocation -> {
            List<CollaboratorToolResponse> tools = invocation.getArgument(1);

            assertEquals(1, tools.size());

            CollaboratorToolResponse visibleTool = tools.get(0);

            assertEquals("PERSONAL", visibleTool.type());
            assertEquals("My visible tool", visibleTool.name());
            assertTrue(visibleTool.visible());
            assertEquals("1", visibleTool.toolId());

            return null;
        }).when(collaboratorMapper).toPublicProfileResponse(eq(collaborator), anyList());

        collaboratorService.getCollaboratorPublicProfile(adIdentifier);

        verify(collaboratorMapper).toPublicProfileResponse(eq(collaborator), anyList());
    }

    /**
     * Vérifie qu'une exception est levée lorsque le collaborateur
     * demandé ne peut pas être retrouvé pour la consultation du profil public.
     */
    @Test
    void shouldThrowExceptionWhenPublicProfileCollaboratorNotFound() {
        String adIdentifier = "unknown";

        when(collaboratorRepository.findById(adIdentifier))
                .thenReturn(Optional.empty());

        assertThrows(
                CollaboratorNotFoundException.class,
                () -> collaboratorService.getCollaboratorPublicProfile(adIdentifier)
        );

        verify(collaboratorRepository).findById(adIdentifier);
        verifyNoInteractions(toolRepository);
        verifyNoInteractions(collaboratorMapper);
    }

    /**
     * Vérifie que le service transforme les collaborateurs trouvés
     * par le repository en réponses destinées à l'annuaire.
     */
    @Test
    void shouldReturnDirectoryResponsesWhenCollaboratorsAreFound() {
        String query = "Java NIORT";

        Collaborator collaborator = new Collaborator(
                "user123",
                "John",
                "Doe",
                "john.doe@alltech.fr",
                "NIORT"
        );

        CollaboratorDirectoryResponse expectedResponse =
                new CollaboratorDirectoryResponse(
                        "user123",
                        "John",
                        "Doe",
                        "NIORT",
                        List.of("Backend Developer"),
                        "https://example.com/photo.jpg",
                        "Java developer",
                        List.of("Java", "Spring Boot")
                );

        when(collaboratorRepository.search(query))
                .thenReturn(List.of(collaborator));

        when(collaboratorMapper.toDirectoryResponse(collaborator))
                .thenReturn(expectedResponse);

        List<CollaboratorDirectoryResponse> result =
                collaboratorService.searchCollaborators(query);

        assertEquals(1, result.size());
        assertEquals(expectedResponse, result.get(0));

        verify(collaboratorRepository).search(query);
        verify(collaboratorMapper).toDirectoryResponse(collaborator);
        verifyNoInteractions(toolRepository);
    }

    /**
     * Vérifie que le service retourne une liste vide lorsque
     * la recherche ne correspond à aucun collaborateur.
     */
    @Test
    void shouldReturnEmptyListWhenNoCollaboratorsMatch() {
        String query = "UnknownSubject";

        when(collaboratorRepository.search(query))
                .thenReturn(List.of());

        List<CollaboratorDirectoryResponse> result =
                collaboratorService.searchCollaborators(query);

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(collaboratorRepository).search(query);
        verifyNoInteractions(toolRepository, collaboratorMapper);
    }

    /**
     * Vérifie que la requête de recherche est transmise au repository
     * sans modification préalable par le service.
     */
    @Test
    void shouldPassSearchQueryUnchangedToRepository() {
        String query = "Java NIORT";

        when(collaboratorRepository.search(query))
                .thenReturn(List.of());

        collaboratorService.searchCollaborators(query);

        verify(collaboratorRepository).search("Java NIORT");
    }

    /**
     * Vérifie la mise à jour des champs du profil personnel
     * à partir des valeurs fournies dans la requête.
     */
    @Test
    void shouldUpdateCollaboratorProfileFields() {
        String adIdentifier = "user123";

        Collaborator collaborator = new Collaborator(
                adIdentifier, "John", "Doe",
                "john.doe@alltech.fr", "NIORT"
        );

        CollaboratorPersonalProfileResponse expectedResponse =
                mock(CollaboratorPersonalProfileResponse.class);

        CollaboratorProfileUpdateRequest request =
                new CollaboratorProfileUpdateRequest(
                        JsonNodeFactory.instance.stringNode("Updated presentation"),
                        JsonNodeFactory.instance.stringNode("https://example.com/new-photo.jpg"),
                        null,
                        null
                );

        when(collaboratorRepository.findById(adIdentifier))
                .thenReturn(Optional.of(collaborator));

        when(collaboratorRepository.save(collaborator))
                .thenReturn(collaborator);

        when(toolRepository.findAll()).thenReturn(List.of());

        when(collaboratorMapper.toPersonalProfileResponse(
                eq(collaborator), anyList()
        )).thenReturn(expectedResponse);

        CollaboratorPersonalProfileResponse result =
                collaboratorService.updateMyProfile(adIdentifier, request);

        assertEquals("Updated presentation", collaborator.getPresentation());
        assertEquals(
                "https://example.com/new-photo.jpg",
                collaborator.getPhotoUrl()
        );
        assertEquals(expectedResponse, result);

        verify(collaboratorRepository).save(collaborator);
    }

    /**
     * Vérifie l'ajout et le retrait de tags lors de la mise à jour
     * du profil d'un collaborateur.
     * <p>
     * Le test contrôle également qu'un tag non présent dans la liste
     * des ajouts et conservé dans la liste des suppressions est retiré.
     */
    @Test
    void shouldAddAndRemoveCollaboratorTags() {
        String adIdentifier = "user123";

        Collaborator collaborator = new Collaborator(
                adIdentifier, "John", "Doe",
                "john.doe@alltech.fr", "NIORT"
        );

        collaborator.setTags(new java.util.ArrayList<>(List.of(
                new Tag("EXPERTISE", "Java"),
                new Tag("SOLICITABLE", "Spring Boot")
        )));

        CollaboratorProfileUpdateRequest request =
                new CollaboratorProfileUpdateRequest(
                        null,
                        null,
                        List.of(
                                new TagUpdateRequest("EXPERTISE", "Python"),
                                new TagUpdateRequest("EXPERTISE", "Java")
                        ),
                        List.of(
                                new TagUpdateRequest("SOLICITABLE", "Spring Boot")
                        )
                );

        when(collaboratorRepository.findById(adIdentifier))
                .thenReturn(Optional.of(collaborator));

        when(collaboratorRepository.save(collaborator))
                .thenReturn(collaborator);

        when(toolRepository.findAll()).thenReturn(List.of());

        when(collaboratorMapper.toPersonalProfileResponse(
                eq(collaborator), anyList()
        )).thenReturn(null);

        collaboratorService.updateMyProfile(adIdentifier, request);

        // Vérifie que Java est conservé et que Python a été ajouté.
        assertEquals(2, collaborator.getTags().size());

        assertTrue(collaborator.getTags().stream()
                .anyMatch(tag -> tag.getValue().equals("Java")));

        assertTrue(collaborator.getTags().stream()
                .anyMatch(tag -> tag.getValue().equals("Python")));

        // Vérifie que le tag Spring Boot a bien été retiré.
        assertFalse(collaborator.getTags().stream()
                .anyMatch(tag -> tag.getValue().equals("Spring Boot")));

        verify(collaboratorRepository).save(collaborator);
    }

    /**
     * Vérifie qu'une tentative de mise à jour du profil d'un collaborateur
     * inexistant déclenche une exception et ne provoque aucune sauvegarde.
     */
    @Test
    void shouldThrowExceptionWhenUpdatingUnknownCollaborator() {
        String adIdentifier = "unknown";

        CollaboratorProfileUpdateRequest request =
                new CollaboratorProfileUpdateRequest(
                        null,
                        null,
                        null,
                        null
                );

        when(collaboratorRepository.findById(adIdentifier))
                .thenReturn(Optional.empty());

        assertThrows(
                CollaboratorNotFoundException.class,
                () -> collaboratorService.updateMyProfile(adIdentifier, request)
        );

        verify(collaboratorRepository, never()).save(any());
        verifyNoInteractions(toolRepository, collaboratorMapper);
    }

    /**
     * Vérifie qu'un collaborateur peut ajouter un outil personnel
     * et que l'outil créé est enregistré avec les informations fournies.
     */
    @Test
    void shouldAddPersonalToolToCollaborator() {
        String adIdentifier = "user123";

        Collaborator collaborator = new Collaborator(
                adIdentifier,
                "John",
                "Doe",
                "john.doe@alltech.fr",
                "NIORT"
        );
        collaborator.setPersonalTools(new ArrayList<>());

        PersonalToolCreateRequest request = new PersonalToolCreateRequest(
                "My Dashboard",
                "Personal project dashboard",
                "https://example.com/dashboard",
                true,
                3
        );

        when(collaboratorRepository.findById(adIdentifier))
                .thenReturn(Optional.of(collaborator));

        when(collaboratorRepository.save(collaborator))
                .thenReturn(collaborator);

        CollaboratorToolResponse result =
                collaboratorService.addPersonalTool(adIdentifier, request);

        assertNotNull(result);
        assertEquals("PERSONAL", result.type());
        assertNotNull(result.toolId());
        assertFalse(result.toolId().isBlank());
        assertEquals("My Dashboard", result.name());
        assertEquals("Personal project dashboard", result.description());
        assertEquals("https://example.com/dashboard", result.url());
        assertTrue(result.visible());
        assertEquals(3, result.position());

        // Vérifie que l'outil créé est également présent dans le collaborateur.
        assertEquals(1, collaborator.getPersonalTools().size());
        assertEquals(result.toolId(), collaborator.getPersonalTools().get(0).getId());

        verify(collaboratorRepository).findById(adIdentifier);
        verify(collaboratorRepository).save(collaborator);
        verifyNoInteractions(toolRepository, collaboratorMapper);
    }

    /**
     * Vérifie que les valeurs par défaut sont appliquées lors de l'ajout
     * d'un outil personnel lorsque la description, la visibilité
     * ou la position ne sont pas renseignées.
     */
    @Test
    void shouldApplyDefaultValuesWhenAddingPersonalTool() {
        String adIdentifier = "user123";

        Collaborator collaborator = new Collaborator(
                adIdentifier,
                "John",
                "Doe",
                "john.doe@alltech.fr",
                "NIORT"
        );
        collaborator.setPersonalTools(new ArrayList<>());

        PersonalToolCreateRequest request = new PersonalToolCreateRequest(
                "My Dashboard",
                null,
                "https://example.com/dashboard",
                null,
                null
        );

        when(collaboratorRepository.findById(adIdentifier))
                .thenReturn(Optional.of(collaborator));

        when(collaboratorRepository.save(collaborator))
                .thenReturn(collaborator);

        CollaboratorToolResponse result =
                collaboratorService.addPersonalTool(adIdentifier, request);

        assertNotNull(result.toolId());
        assertTrue(result.visible());
        assertEquals(0, result.position());
        assertNull(result.description());

        verify(collaboratorRepository).save(collaborator);
    }

    /**
     * Vérifie qu'une exception est levée lorsqu'un outil personnel
     * est ajouté à un collaborateur inexistant, sans sauvegarde.
     */
    @Test
    void shouldThrowExceptionWhenAddingPersonalToolToUnknownCollaborator() {
        String adIdentifier = "unknown";

        PersonalToolCreateRequest request = new PersonalToolCreateRequest(
                "My Dashboard",
                "Personal project dashboard",
                "https://example.com/dashboard",
                true,
                0
        );

        when(collaboratorRepository.findById(adIdentifier))
                .thenReturn(Optional.empty());

        assertThrows(
                CollaboratorNotFoundException.class,
                () -> collaboratorService.addPersonalTool(adIdentifier, request)
        );

        verify(collaboratorRepository).findById(adIdentifier);
        verify(collaboratorRepository, never()).save(any());
        verifyNoInteractions(toolRepository, collaboratorMapper);
    }

    /**
     * Vérifie que tous les champs d'un outil personnel peuvent être
     * modifiés à partir d'une requête de mise à jour.
     */
    @Test
    void shouldUpdateAllPersonalToolFields() {
        String adIdentifier = "user123";
        String toolId = "tool-123";

        Collaborator collaborator = new Collaborator(
                adIdentifier, "John", "Doe",
                "john.doe@alltech.fr", "NIORT"
        );

        PersonalTool personalTool = new PersonalTool(
                toolId, "Old name", "Old description",
                "https://old.example.com", true, 0
        );

        collaborator.setPersonalTools(new ArrayList<>(List.of(personalTool)));

        PersonalToolUpdateRequest request = new PersonalToolUpdateRequest(
                JsonNodeFactory.instance.stringNode("New name"),
                JsonNodeFactory.instance.stringNode("New description"),
                JsonNodeFactory.instance.stringNode("https://new.example.com"),
                JsonNodeFactory.instance.booleanNode(false),
                JsonNodeFactory.instance.numberNode(5)
        );

        when(collaboratorRepository.findById(adIdentifier))
                .thenReturn(Optional.of(collaborator));

        when(collaboratorRepository.save(collaborator))
                .thenReturn(collaborator);

        CollaboratorToolResponse result =
                collaboratorService.updatePersonalTool(adIdentifier, toolId, request);

        assertEquals("PERSONAL", result.type());
        assertEquals(toolId, result.toolId());
        assertEquals("New name", result.name());
        assertEquals("New description", result.description());
        assertEquals("https://new.example.com", result.url());
        assertFalse(result.visible());
        assertEquals(5, result.position());

        verify(collaboratorRepository).save(collaborator);
    }

    /**
     * Vérifie que seuls les champs explicitement renseignés dans la requête
     * sont modifiés et que les autres propriétés de l'outil sont conservées.
     */
    @Test
    void shouldUpdateOnlyProvidedPersonalToolFields() {
        String adIdentifier = "user123";
        String toolId = "tool-123";

        Collaborator collaborator = new Collaborator(
                adIdentifier, "John", "Doe",
                "john.doe@alltech.fr", "NIORT"
        );

        PersonalTool personalTool = new PersonalTool(
                toolId, "Original name", "Original description",
                "https://original.example.com", true, 2
        );

        collaborator.setPersonalTools(new ArrayList<>(List.of(personalTool)));

        PersonalToolUpdateRequest request = new PersonalToolUpdateRequest(
                JsonNodeFactory.instance.stringNode("Updated name"),
                null,
                null,
                null,
                null
        );

        when(collaboratorRepository.findById(adIdentifier))
                .thenReturn(Optional.of(collaborator));

        when(collaboratorRepository.save(collaborator))
                .thenReturn(collaborator);

        CollaboratorToolResponse result =
                collaboratorService.updatePersonalTool(adIdentifier, toolId, request);

        assertEquals("Updated name", result.name());
        assertEquals("Original description", result.description());
        assertEquals("https://original.example.com", result.url());
        assertTrue(result.visible());
        assertEquals(2, result.position());

        verify(collaboratorRepository).save(collaborator);
    }

    /**
     * Vérifie qu'une description peut être explicitement effacée
     * en transmettant un nœud JSON null dans la requête de mise à jour.
     */
    @Test
    void shouldClearPersonalToolDescriptionWhenExplicitlySetToNull() {
        String adIdentifier = "user123";
        String toolId = "tool-123";

        Collaborator collaborator = new Collaborator(
                adIdentifier, "John", "Doe",
                "john.doe@alltech.fr", "NIORT"
        );

        PersonalTool personalTool = new PersonalTool(
                toolId, "My Tool", "Existing description",
                "https://example.com", true, 0
        );

        collaborator.setPersonalTools(new ArrayList<>(List.of(personalTool)));

        PersonalToolUpdateRequest request = new PersonalToolUpdateRequest(
                null,
                JsonNodeFactory.instance.nullNode(),
                null,
                null,
                null
        );

        when(collaboratorRepository.findById(adIdentifier))
                .thenReturn(Optional.of(collaborator));

        when(collaboratorRepository.save(collaborator))
                .thenReturn(collaborator);

        CollaboratorToolResponse result =
                collaboratorService.updatePersonalTool(adIdentifier, toolId, request);

        assertNull(result.description());

        verify(collaboratorRepository).save(collaborator);
    }

    /**
     * Vérifie que les valeurs invalides d'une requête de mise à jour
     * d'outil personnel sont rejetées et qu'aucune sauvegarde n'est effectuée.
     * <p>
     * Les cas testés couvrent notamment les champs texte vides,
     * une visibilité explicitement nulle et une position négative.
     */
    @Test
    void shouldRejectInvalidPersonalToolValues() {
        String adIdentifier = "user123";
        String toolId = "tool-123";

        Collaborator collaborator = new Collaborator(
                adIdentifier, "John", "Doe",
                "john.doe@alltech.fr", "NIORT"
        );

        collaborator.setPersonalTools(new ArrayList<>(List.of(
                new PersonalTool(
                        toolId, "My Tool", "Description",
                        "https://example.com", true, 0
                )
        )));

        when(collaboratorRepository.findById(adIdentifier))
                .thenReturn(Optional.of(collaborator));

        List<PersonalToolUpdateRequest> invalidRequests = List.of(
                new PersonalToolUpdateRequest(
                        JsonNodeFactory.instance.stringNode(" "),
                        null, null, null, null
                ),
                new PersonalToolUpdateRequest(
                        null, null,
                        JsonNodeFactory.instance.stringNode(" "),
                        null, null
                ),
                new PersonalToolUpdateRequest(
                        null, null, null,
                        JsonNodeFactory.instance.nullNode(),
                        null
                ),
                new PersonalToolUpdateRequest(
                        null, null, null, null,
                        JsonNodeFactory.instance.numberNode(-1)
                )
        );

        // Chaque requête invalide doit être rejetée par le service.
        for (PersonalToolUpdateRequest request : invalidRequests) {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> collaboratorService.updatePersonalTool(
                            adIdentifier, toolId, request
                    )
            );
        }

        // Aucune des requêtes invalides ne doit entraîner de sauvegarde.
        verify(collaboratorRepository, never()).save(any());
    }

    /**
     * Vérifie qu'une exception est levée lorsqu'un outil personnel
     * demandé pour modification n'existe pas dans le collaborateur.
     */
    @Test
    void shouldThrowExceptionWhenPersonalToolNotFound() {
        String adIdentifier = "user123";

        Collaborator collaborator = new Collaborator(
                adIdentifier, "John", "Doe",
                "john.doe@alltech.fr", "NIORT"
        );

        collaborator.setPersonalTools(new ArrayList<>());

        PersonalToolUpdateRequest request = new PersonalToolUpdateRequest(
                JsonNodeFactory.instance.stringNode("Updated name"),
                null, null, null, null
        );

        when(collaboratorRepository.findById(adIdentifier))
                .thenReturn(Optional.of(collaborator));

        assertThrows(
                IllegalArgumentException.class,
                () -> collaboratorService.updatePersonalTool(
                        adIdentifier, "unknown-tool", request
                )
        );

        verify(collaboratorRepository, never()).save(any());
    }

    /**
     * Vérifie qu'une exception est levée lorsqu'une tentative de mise à jour
     * d'outil personnel concerne un collaborateur inexistant.
     */
    @Test
    void shouldThrowExceptionWhenUpdatingPersonalToolOfUnknownCollaborator() {
        String adIdentifier = "unknown";

        PersonalToolUpdateRequest request = new PersonalToolUpdateRequest(
                JsonNodeFactory.instance.stringNode("Updated name"),
                null, null, null, null
        );

        when(collaboratorRepository.findById(adIdentifier))
                .thenReturn(Optional.empty());

        assertThrows(
                CollaboratorNotFoundException.class,
                () -> collaboratorService.updatePersonalTool(
                        adIdentifier, "tool-123", request
                )
        );

        verify(collaboratorRepository, never()).save(any());
        verifyNoInteractions(toolRepository, collaboratorMapper);
    }

    /**
     * Vérifie qu'un outil personnel peut être supprimé du collaborateur
     * sans affecter les autres outils présents dans sa liste.
     */
    @Test
    void deletePersonalTool_shouldRemoveToolAndSaveCollaborator() {
        PersonalTool toolToDelete = new PersonalTool();
        toolToDelete.setId("tool-1");
        toolToDelete.setName("Tool to delete");

        PersonalTool otherTool = new PersonalTool();
        otherTool.setId("tool-2");
        otherTool.setName("Tool to keep");

        Collaborator collaborator = new Collaborator();
        collaborator.setAdIdentifier("user-1");
        collaborator.setPersonalTools(new ArrayList<>(List.of(toolToDelete, otherTool)));

        when(collaboratorRepository.findById("user-1"))
                .thenReturn(Optional.of(collaborator));

        collaboratorService.deletePersonalTool("user-1", "tool-1");

        // Vérifie que seul l'outil ciblé a été supprimé.
        assertEquals(1, collaborator.getPersonalTools().size());
        assertEquals("tool-2", collaborator.getPersonalTools().get(0).getId());

        verify(collaboratorRepository).save(collaborator);
    }

    /**
     * Vérifie qu'une exception est levée lorsque l'outil personnel
     * à supprimer n'existe pas dans la liste du collaborateur.
     */
    @Test
    void deletePersonalTool_shouldThrowWhenToolDoesNotExist() {
        Collaborator collaborator = new Collaborator();
        collaborator.setAdIdentifier("user-1");
        collaborator.setPersonalTools(new ArrayList<>());

        when(collaboratorRepository.findById("user-1"))
                .thenReturn(Optional.of(collaborator));

        assertThrows(
                IllegalArgumentException.class,
                () -> collaboratorService.deletePersonalTool("user-1", "unknown-tool")
        );

        verify(collaboratorRepository, never()).save(any(Collaborator.class));
    }

    /**
     * Vérifie qu'une exception est levée lorsque l'outil personnel
     * doit être supprimé pour un collaborateur inexistant.
     */
    @Test
    void deletePersonalTool_shouldThrowWhenCollaboratorDoesNotExist() {
        when(collaboratorRepository.findById("unknown-user"))
                .thenReturn(Optional.empty());

        assertThrows(
                CollaboratorNotFoundException.class,
                () -> collaboratorService.deletePersonalTool("unknown-user", "tool-1")
        );

        verify(collaboratorRepository, never()).save(any(Collaborator.class));
    }

    /**
     * Vérifie que les préférences d'outils officiels peuvent être remplacées
     * sans modifier les outils personnels du collaborateur.
     * <p>
     * Le test contrôle également la conservation des identifiants,
     * des paramètres de visibilité et de l'ordre des préférences.
     */
    @Test
    void shouldReplaceToolPreferencesAndPreservePersonalTools() {
        String adIdentifier = "user123";

        Collaborator collaborator = new Collaborator(
                adIdentifier, "John", "Doe",
                "john.doe@alltech.fr", "NIORT"
        );

        collaborator.setToolPreferences(new ArrayList<>(List.of(
                new ToolPreference("old-tool", false, 5)
        )));

        PersonalTool personalTool = new PersonalTool(
                "personal-1", "My Tool", "Description",
                "https://example.com", true, 2
        );
        collaborator.setPersonalTools(new ArrayList<>(List.of(personalTool)));

        List<ToolPreferenceUpdateRequest> requests = List.of(
                new ToolPreferenceUpdateRequest("teams", false, 1),
                new ToolPreferenceUpdateRequest("moocit", true, 2)
        );

        when(collaboratorRepository.findById(adIdentifier))
                .thenReturn(Optional.of(collaborator));

        when(toolRepository.findAll()).thenReturn(List.of(
                new Tool("teams", "Teams", "Communication", "https://teams.example.com"),
                new Tool("moocit", "MOOCit", "Learning", "https://moocit.example.com")
        ));

        collaboratorService.updateToolPreferences(adIdentifier, requests);

        assertEquals(2, collaborator.getToolPreferences().size());

        assertEquals("teams", collaborator.getToolPreferences().get(0).getToolId());
        assertFalse(collaborator.getToolPreferences().get(0).isVisible());
        assertEquals(1, collaborator.getToolPreferences().get(0).getPosition());

        assertEquals("moocit", collaborator.getToolPreferences().get(1).getToolId());
        assertTrue(collaborator.getToolPreferences().get(1).isVisible());
        assertEquals(2, collaborator.getToolPreferences().get(1).getPosition());

        // Vérifie que la liste des outils personnels n'a pas été remplacée.
        assertEquals(1, collaborator.getPersonalTools().size());
        assertSame(personalTool, collaborator.getPersonalTools().get(0));

        verify(collaboratorRepository).save(collaborator);
    }

    /**
     * Vérifie qu'une requête contenant une liste vide de préférences
     * entraîne la suppression des préférences d'outils officiels existantes.
     */
    @Test
    void shouldClearToolPreferencesWhenRequestIsEmpty() {
        String adIdentifier = "user123";

        Collaborator collaborator = new Collaborator(
                adIdentifier, "John", "Doe",
                "john.doe@alltech.fr", "NIORT"
        );

        collaborator.setToolPreferences(new ArrayList<>(List.of(
                new ToolPreference("teams", false, 3)
        )));

        when(collaboratorRepository.findById(adIdentifier))
                .thenReturn(Optional.of(collaborator));

        when(toolRepository.findAll()).thenReturn(List.of());

        collaboratorService.updateToolPreferences(adIdentifier, List.of());

        assertTrue(collaborator.getToolPreferences().isEmpty());

        verify(collaboratorRepository).save(collaborator);
    }

    /**
     * Vérifie que les préférences contenant plusieurs entrées pour
     * le même outil officiel sont rejetées avant toute consultation
     * du catalogue ou sauvegarde du collaborateur.
     */
    @Test
    void shouldRejectDuplicateToolPreferences() {
        String adIdentifier = "user123";

        Collaborator collaborator = new Collaborator(
                adIdentifier, "John", "Doe",
                "john.doe@alltech.fr", "NIORT"
        );

        List<ToolPreferenceUpdateRequest> requests = List.of(
                new ToolPreferenceUpdateRequest("teams", true, 0),
                new ToolPreferenceUpdateRequest("teams", false, 1)
        );

        when(collaboratorRepository.findById(adIdentifier))
                .thenReturn(Optional.of(collaborator));

        assertThrows(
                IllegalArgumentException.class,
                () -> collaboratorService.updateToolPreferences(adIdentifier, requests)
        );

        verify(toolRepository, never()).findAll();
        verify(collaboratorRepository, never()).save(any());
    }

    /**
     * Vérifie que les préférences faisant référence à un outil absent
     * du catalogue officiel sont rejetées et ne sont pas enregistrées.
     */
    @Test
    void shouldRejectPreferencesForUnknownOfficialTools() {
        String adIdentifier = "user123";

        Collaborator collaborator = new Collaborator(
                adIdentifier, "John", "Doe",
                "john.doe@alltech.fr", "NIORT"
        );

        List<ToolPreferenceUpdateRequest> requests = List.of(
                new ToolPreferenceUpdateRequest("unknown-tool", true, 0)
        );

        when(collaboratorRepository.findById(adIdentifier))
                .thenReturn(Optional.of(collaborator));

        when(toolRepository.findAll()).thenReturn(List.of(
                new Tool("teams", "Teams", "Communication", "https://teams.example.com")
        ));

        assertThrows(
                IllegalArgumentException.class,
                () -> collaboratorService.updateToolPreferences(adIdentifier, requests)
        );

        verify(collaboratorRepository, never()).save(any());
    }

    /**
     * Vérifie qu'une exception est levée lorsque les préférences
     * d'outils sont mises à jour pour un collaborateur inexistant.
     */
    @Test
    void shouldThrowExceptionWhenUpdatingPreferencesOfUnknownCollaborator() {
        String adIdentifier = "unknown";

        when(collaboratorRepository.findById(adIdentifier))
                .thenReturn(Optional.empty());

        assertThrows(
                CollaboratorNotFoundException.class,
                () -> collaboratorService.updateToolPreferences(
                        adIdentifier,
                        List.of(new ToolPreferenceUpdateRequest("teams", true, 0))
                )
        );

        verify(collaboratorRepository, never()).save(any());
        verifyNoInteractions(toolRepository);
    }
}