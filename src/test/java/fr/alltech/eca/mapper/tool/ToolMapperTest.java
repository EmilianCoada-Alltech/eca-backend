package fr.alltech.eca.mapper.tool;

import fr.alltech.eca.dto.tool.ToolResponse;
import fr.alltech.eca.model.tool.Tool;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ToolMapperTest {

    private final ToolMapper toolMapper = new ToolMapper();

    @Test
    void shouldMapToolToResponse() {
        Tool tool = new Tool(
                "MOOCIT",
                "MOOCit",
                "Online learning platform",
                "https://moocit.example.com"
        );

        ToolResponse result = toolMapper.toResponse(tool);

        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo("MOOCIT");
        assertThat(result.name()).isEqualTo("MOOCit");
        assertThat(result.description()).isEqualTo("Online learning platform");
        assertThat(result.url()).isEqualTo("https://moocit.example.com");
    }

    @Test
    void shouldMapToolWithNullDescription() {
        Tool tool = new Tool(
                "TEAMS",
                "Microsoft Teams",
                null,
                "https://teams.microsoft.com"
        );

        ToolResponse result = toolMapper.toResponse(tool);

        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo("TEAMS");
        assertThat(result.description()).isNull();
    }

    @Test
    void shouldReturnNullWhenToolIsNull() {
        ToolResponse result = toolMapper.toResponse(null);

        assertThat(result).isNull();
    }
}