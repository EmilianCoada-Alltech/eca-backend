package fr.alltech.eca.mapper.tool;

import fr.alltech.eca.dto.tool.ToolResponse;
import fr.alltech.eca.model.tool.Tool;
import org.springframework.stereotype.Component;

@Component
public class ToolMapper {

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