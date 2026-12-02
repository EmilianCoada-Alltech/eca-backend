package fr.alltech.eca.service.tool;

import fr.alltech.eca.model.tool.Tool;
import fr.alltech.eca.repository.tool.ToolRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests unitaires du service {@link ToolService}.
 * Vérifie la récupération du catalogue des outils et la recherche
 * d'un outil par son identifiant à l'aide d'un repository simulé.
 */
@ExtendWith(MockitoExtension.class)
class ToolServiceTest {

    @Mock
    private ToolRepository toolRepository;

    @InjectMocks
    private ToolService toolService;

    private Tool tool;

    /**
     * Initialise un outil de référence utilisé dans les différents tests.
     */
    @BeforeEach
    void setUp() {
        tool = new Tool(
                "MOOCIT",
                "MOOCit",
                "Online learning platform",
                "https://moocit.example.com"
        );
    }

    /**
     * Vérifie que le service retourne la liste des outils fournie
     * par le repository avec les informations attendues.
     */
    @Test
    void shouldReturnAllTools() {
        // Simule un catalogue contenant l'outil de référence.
        when(toolRepository.findAll()).thenReturn(List.of(tool));

        List<Tool> result = toolService.getAllTools();

        // Vérifie le nombre d'outils retournés et leurs informations principales.
        assertThat(result).hasSize(1);
        assertThat(result.getFirst().getId()).isEqualTo("MOOCIT");
        assertThat(result.getFirst().getName()).isEqualTo("MOOCit");

        verify(toolRepository).findAll();
    }

    /**
     * Vérifie que le service retourne une liste vide lorsque
     * le catalogue ne contient aucun outil.
     */
    @Test
    void shouldReturnEmptyListWhenNoToolsExist() {
        when(toolRepository.findAll()).thenReturn(List.of());

        List<Tool> result = toolService.getAllTools();

        assertThat(result).isEmpty();

        verify(toolRepository).findAll();
    }

    /**
     * Vérifie que le service retourne l'outil correspondant
     * lorsqu'un identifiant existant est fourni.
     */
    @Test
    void shouldReturnToolWhenIdExists() {
        when(toolRepository.findById("MOOCIT"))
                .thenReturn(Optional.of(tool));

        Optional<Tool> result = toolService.getToolById("MOOCIT");

        assertThat(result).isPresent();
        assertThat(result.get().getName()).isEqualTo("MOOCit");

        verify(toolRepository).findById("MOOCIT");
    }

    /**
     * Vérifie que le service retourne un Optional vide lorsqu'aucun
     * outil ne correspond à l'identifiant demandé.
     */
    @Test
    void shouldReturnEmptyWhenToolDoesNotExist() {
        when(toolRepository.findById("UNKNOWN"))
                .thenReturn(Optional.empty());

        Optional<Tool> result = toolService.getToolById("UNKNOWN");

        assertThat(result).isEmpty();

        verify(toolRepository).findById("UNKNOWN");
    }
}