package fr.alltech.eca.controller.tool;

import fr.alltech.eca.dto.tool.ToolResponse;
import fr.alltech.eca.mapper.tool.ToolMapper;
import fr.alltech.eca.model.tool.Tool;
import fr.alltech.eca.service.tool.ToolService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests des endpoints REST du contrôleur des outils.
 *
 * <p>Les tests utilisent {@link WebMvcTest} et {@link MockMvc} afin de vérifier
 * le comportement HTTP du contrôleur sans démarrer l'ensemble de l'application.
 * Les dépendances métier et de conversion sont simulées avec Mockito.</p>
 */
@WebMvcTest(ToolController.class)
class ToolControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ToolService toolService;

    @MockitoBean
    private ToolMapper toolMapper;

    /**
     * Vérifie que l'endpoint retourne la liste complète des outils.
     *
     * <p>Le test contrôle le statut HTTP, les principales propriétés de l'outil
     * retourné et les appels effectués au service et au mapper.</p>
     */
    @Test
    void shouldReturnAllTools() throws Exception {
        Tool tool = new Tool(
                "MOOCIT",
                "MOOCit",
                "Online learning platform",
                "https://moocit.example.com"
        );

        ToolResponse response = new ToolResponse(
                "MOOCIT",
                "MOOCit",
                "Online learning platform",
                "https://moocit.example.com"
        );

        when(toolService.getAllTools()).thenReturn(List.of(tool));
        when(toolMapper.toResponse(tool)).thenReturn(response);

        mockMvc.perform(get("/api/tools"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("MOOCIT"))
                .andExpect(jsonPath("$[0].name").value("MOOCit"))
                .andExpect(jsonPath("$[0].description").value("Online learning platform"))
                .andExpect(jsonPath("$[0].url").value("https://moocit.example.com"));

        // Vérifie que le service est appelé et que chaque outil retourné est converti en DTO.
        verify(toolService).getAllTools();
        verify(toolMapper).toResponse(tool);
    }

    /**
     * Vérifie que l'endpoint retourne une liste vide lorsque aucun outil n'existe.
     *
     * <p>Le mapper ne doit pas être sollicité puisqu'aucun objet n'est à convertir.</p>
     */
    @Test
    void shouldReturnEmptyListWhenNoToolsExist() throws Exception {
        when(toolService.getAllTools()).thenReturn(List.of());

        mockMvc.perform(get("/api/tools"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(toolService).getAllTools();
        verifyNoInteractions(toolMapper);
    }

    /**
     * Vérifie la récupération d'un outil à partir de son identifiant.
     *
     * <p>Le test contrôle le statut HTTP et les propriétés de l'outil retourné,
     * ainsi que l'utilisation du service et du mapper.</p>
     */
    @Test
    void shouldReturnToolWhenIdExists() throws Exception {
        Tool tool = new Tool(
                "TEAMS",
                "Microsoft Teams",
                "Collaboration platform",
                "https://teams.microsoft.com"
        );

        ToolResponse response = new ToolResponse(
                "TEAMS",
                "Microsoft Teams",
                "Collaboration platform",
                "https://teams.microsoft.com"
        );

        when(toolService.getToolById("TEAMS")).thenReturn(Optional.of(tool));
        when(toolMapper.toResponse(tool)).thenReturn(response);

        mockMvc.perform(get("/api/tools/TEAMS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("TEAMS"))
                .andExpect(jsonPath("$.name").value("Microsoft Teams"))
                .andExpect(jsonPath("$.description").value("Collaboration platform"))
                .andExpect(jsonPath("$.url").value("https://teams.microsoft.com"));

        verify(toolService).getToolById("TEAMS");
        verify(toolMapper).toResponse(tool);
    }

    /**
     * Vérifie que la recherche d'un identifiant inexistant retourne une erreur 404.
     *
     * <p>Le mapper ne doit pas être appelé puisqu'aucun outil n'a été trouvé.</p>
     */
    @Test
    void shouldReturnNotFoundWhenToolDoesNotExist() throws Exception {
        when(toolService.getToolById("UNKNOWN")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/tools/UNKNOWN"))
                .andExpect(status().isNotFound());

        verify(toolService).getToolById("UNKNOWN");
        verifyNoInteractions(toolMapper);
    }
}