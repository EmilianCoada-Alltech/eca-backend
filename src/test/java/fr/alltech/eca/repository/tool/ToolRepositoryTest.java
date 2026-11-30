
package fr.alltech.eca.repository.tool;

import fr.alltech.eca.model.tool.Tool;
import fr.alltech.eca.repository.ToolRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.mongodb.test.autoconfigure.DataMongoTest;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests d'intégration du repository Tool.
 * Vérifie la persistance, la récupération et la suppression
 * des outils dans MongoDB.
 */
@DataMongoTest
class ToolRepositoryTest {

    @Autowired
    private ToolRepository toolRepository;

    /**
     * Supprime les données de la collection après chaque test
     * afin d'éviter toute interférence entre les exécutions.
     */
    @AfterEach
    void cleanUp() {
        toolRepository.deleteAll();
    }

    /**
     * Vérifie qu'un outil peut être enregistré puis récupéré
     * avec toutes ses informations.
     */
    @Test
    void shouldSaveAndRetrieveTool() {
        Tool tool = new Tool(
                "CONFLUENCE",
                "Confluence",
                "Internal documentation platform",
                "https://example.com"
        );

        Tool savedTool = toolRepository.save(tool);

        assertThat(savedTool.getId()).isEqualTo("CONFLUENCE");

        assertThat(toolRepository.findById("CONFLUENCE"))
                .isPresent()
                .get()
                .satisfies(found -> {
                    assertThat(found.getId()).isEqualTo("CONFLUENCE");
                    assertThat(found.getName()).isEqualTo("Confluence");
                    assertThat(found.getDescription())
                            .isEqualTo("Internal documentation platform");
                    assertThat(found.getUrl()).isEqualTo("https://example.com");
                });
    }

    /**
     * Vérifie qu'un outil peut être enregistré sans description.
     */
    @Test
    void shouldSaveToolWithoutDescription() {
        Tool tool = new Tool(
                "TEAMS",
                "Microsoft Teams",
                null,
                "https://teams.microsoft.com"
        );

        toolRepository.save(tool);

        assertThat(toolRepository.findById("TEAMS"))
                .isPresent()
                .get()
                .satisfies(found -> {
                    assertThat(found.getName()).isEqualTo("Microsoft Teams");
                    assertThat(found.getDescription()).isNull();
                    assertThat(found.getUrl())
                            .isEqualTo("https://teams.microsoft.com");
                });
    }

    /**
     * Vérifie qu'un outil peut être supprimé directement
     * à partir de son identifiant.
     */
    @Test
    void shouldDeleteToolById() {
        Tool tool = new Tool(
                "CONFLUENCE",
                "Confluence",
                "Internal documentation platform",
                "https://example.com"
        );

        toolRepository.save(tool);

        toolRepository.deleteById("CONFLUENCE");

        assertThat(toolRepository.findById("CONFLUENCE")).isEmpty();
    }
}
