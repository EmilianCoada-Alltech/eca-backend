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

@WebMvcTest(ToolController.class)
class ToolControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ToolService toolService;

    @MockitoBean
    private ToolMapper toolMapper;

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

        verify(toolService).getAllTools();
        verify(toolMapper).toResponse(tool);
    }

    @Test
    void shouldReturnEmptyListWhenNoToolsExist() throws Exception {
        when(toolService.getAllTools()).thenReturn(List.of());

        mockMvc.perform(get("/api/tools"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(toolService).getAllTools();
        verifyNoInteractions(toolMapper);
    }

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

    @Test
    void shouldReturnNotFoundWhenToolDoesNotExist() throws Exception {
        when(toolService.getToolById("UNKNOWN")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/tools/UNKNOWN"))
                .andExpect(status().isNotFound());

        verify(toolService).getToolById("UNKNOWN");
        verifyNoInteractions(toolMapper);
    }
}