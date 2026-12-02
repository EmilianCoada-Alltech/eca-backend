package fr.alltech.eca.mapper.tool;

import fr.alltech.eca.dto.tool.ToolResponse;
import fr.alltech.eca.model.tool.Tool;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests unitaires du mapper des outils.
 *
 * <p>Vérifie la conversion d'une entité {@link Tool} en {@link ToolResponse},
 * y compris la gestion d'une description absente et d'un outil null.</p>
 */
class ToolMapperTest {

    private final ToolMapper toolMapper = new ToolMapper();

    /**
     * Vérifie la conversion d'un outil avec toutes ses propriétés renseignées.
     *
     * <p>Les identifiants, le nom, la description et l'URL doivent être
     * correctement repris dans le DTO de réponse.</p>
     */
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

    /**
     * Vérifie que le mapper conserve une description nulle lors de la conversion.
     *
     * <p>L'absence de description ne doit pas empêcher la création du DTO.</p>
     */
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

    /**
     * Vérifie que le mapper retourne null lorsqu'aucun outil ne lui est fourni.
     */
    @Test
    void shouldReturnNullWhenToolIsNull() {
        ToolResponse result = toolMapper.toResponse(null);

        assertThat(result).isNull();
    }
}