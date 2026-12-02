package fr.alltech.eca.service.tool;

import fr.alltech.eca.model.tool.Tool;
import fr.alltech.eca.repository.tool.ToolRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Gère les opérations métier liées au catalogue des outils officiels.
 * S'appuie sur ToolRepository pour accéder aux outils enregistrés dans MongoDB.
 */
@Service
public class ToolService {

    private final ToolRepository toolRepository;

    /**
     * Initialise le service avec le repository des outils.
     *
     * @param toolRepository repository utilisé pour accéder aux données des outils
     */
    public ToolService(ToolRepository toolRepository) {
        this.toolRepository = toolRepository;
    }

    /**
     * Récupère l'ensemble des outils enregistrés dans le catalogue.
     *
     * @return liste de tous les outils
     */
    public List<Tool> getAllTools() {
        return toolRepository.findAll();
    }

    /**
     * Recherche un outil à partir de son identifiant.
     *
     * @param id identifiant de l'outil recherché
     * @return Optional contenant l'outil si celui-ci existe, ou vide dans le cas contraire
     */
    public Optional<Tool> getToolById(String id) {
        return toolRepository.findById(id);
    }
}