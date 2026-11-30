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

@ExtendWith(MockitoExtension.class)
class ToolServiceTest {

    @Mock
    private ToolRepository toolRepository;

    @InjectMocks
    private ToolService toolService;

    private Tool tool;

    @BeforeEach
    void setUp() {
        tool = new Tool(
                "MOOCIT",
                "MOOCit",
                "Online learning platform",
                "https://moocit.example.com"
        );
    }

    @Test
    void shouldReturnAllTools() {
        when(toolRepository.findAll()).thenReturn(List.of(tool));

        List<Tool> result = toolService.getAllTools();

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().getId()).isEqualTo("MOOCIT");
        assertThat(result.getFirst().getName()).isEqualTo("MOOCit");

        verify(toolRepository).findAll();
    }

    @Test
    void shouldReturnEmptyListWhenNoToolsExist() {
        when(toolRepository.findAll()).thenReturn(List.of());

        List<Tool> result = toolService.getAllTools();

        assertThat(result).isEmpty();

        verify(toolRepository).findAll();
    }

    @Test
    void shouldReturnToolWhenIdExists() {
        when(toolRepository.findById("MOOCIT"))
                .thenReturn(Optional.of(tool));

        Optional<Tool> result = toolService.getToolById("MOOCIT");

        assertThat(result).isPresent();
        assertThat(result.get().getName()).isEqualTo("MOOCit");

        verify(toolRepository).findById("MOOCIT");
    }

    @Test
    void shouldReturnEmptyWhenToolDoesNotExist() {
        when(toolRepository.findById("UNKNOWN"))
                .thenReturn(Optional.empty());

        Optional<Tool> result = toolService.getToolById("UNKNOWN");

        assertThat(result).isEmpty();

        verify(toolRepository).findById("UNKNOWN");
    }
}