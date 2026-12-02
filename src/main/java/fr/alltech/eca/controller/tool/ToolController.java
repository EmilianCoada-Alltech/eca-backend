package fr.alltech.eca.controller.tool;

import fr.alltech.eca.dto.tool.ToolResponse;
import fr.alltech.eca.mapper.tool.ToolMapper;
import fr.alltech.eca.service.tool.ToolService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Expose les endpoints permettant de consulter le catalogue des outils officiels.
 */
@RestController
@RequestMapping("/api/tools")
public class ToolController {

    private final ToolService toolService;
    private final ToolMapper toolMapper;

    public ToolController(
            ToolService toolService,
            ToolMapper toolMapper
    ) {
        this.toolService = toolService;
        this.toolMapper = toolMapper;
    }

    /**
     * Récupère la liste de tous les outils enregistrés dans le catalogue.
     *
     * @return la liste des outils convertis en DTO de réponse
     */
    @GetMapping
    public ResponseEntity<List<ToolResponse>> getTools() {
        List<ToolResponse> tools = toolService.getAllTools()
                .stream()
                .map(toolMapper::toResponse)
                .toList();

        return ResponseEntity.ok(tools);
    }

    /**
     * Récupère un outil à partir de son identifiant.
     *
     * @param id identifiant de l'outil recherché
     * @return les informations de l'outil si celui-ci existe,
     * ou une réponse HTTP 404 s'il est introuvable
     */
    @GetMapping("/{id}")
    public ResponseEntity<ToolResponse> getToolById(@PathVariable String id) {
        return toolService.getToolById(id)
                .map(toolMapper::toResponse)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}