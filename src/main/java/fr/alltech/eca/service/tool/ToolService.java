package fr.alltech.eca.service.tool;

import fr.alltech.eca.model.tool.Tool;
import fr.alltech.eca.repository.tool.ToolRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ToolService {

    private final ToolRepository toolRepository;

    public ToolService(ToolRepository toolRepository) {
        this.toolRepository = toolRepository;
    }

    public List<Tool> getAllTools() {
        return toolRepository.findAll();
    }

    public Optional<Tool> getToolById(String id) {
        return toolRepository.findById(id);
    }
}
