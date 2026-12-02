package fr.alltech.eca.mapper.tool;

import fr.alltech.eca.dto.tool.ToolResponse;
import fr.alltech.eca.model.tool.Tool;
import org.springframework.stereotype.Component;

/**
 * Assure la conversion des modèles d'outil en DTO destinés aux réponses de l'API.
 */
@Component
public class ToolMapper {

    /**
     * Convertit un outil du catalogue en DTO de réponse.
     *
     * @param tool outil à convertir
     * @return DTO contenant les informations de l'outil, ou null si l'outil est null
     */
    public ToolResponse toResponse(Tool tool) {
        if (tool == null) {
            return null;
        }

        return new ToolResponse(
                tool.getId(),
                tool.getName(),
                tool.getDescription(),
                tool.getUrl()
        );
    }
}