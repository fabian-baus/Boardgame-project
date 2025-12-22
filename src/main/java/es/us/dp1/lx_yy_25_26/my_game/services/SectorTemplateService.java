package es.us.dp1.lx_yy_25_26.my_game.services;

import es.us.dp1.lx_yy_25_26.my_game.model.board.SectorTemplate;
import es.us.dp1.lx_yy_25_26.my_game.model.board.SectorTemplateLoader;
import org.jpatterns.jee.ModelViewController;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional; // Import Optional
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@ModelViewController.Model
public class SectorTemplateService {

    private final Map<String, SectorTemplate> templatesByName;

    public SectorTemplateService() {
        System.out.println("--- [SectorTemplateService] Loading Sector Templates ---");
        List<SectorTemplate> templates = SectorTemplateLoader.loadAll();

        this.templatesByName = templates.stream()
                .collect(Collectors.toMap(
                        SectorTemplate::getName, // Use getter
                        Function.identity()
                ));

        // --- ADDED LOGGING ---
        System.out.println("--- [SectorTemplateService] Successfully loaded " + templatesByName.size() + " templates ---");
        templatesByName.keySet().forEach(name ->
            System.out.println("    > Loaded template key: \"" + name + "\"")
        );
        System.out.println("---------------------------------------------------------");
        // --- END OF LOGGING ---
    }

    public List<SectorTemplate> getAllTemplates() {
        return List.copyOf(templatesByName.values());
    }

    /**
     * Finds a template by its name.
     *
     * @param name The name of the template (case-sensitive).
     * @return An Optional containing the template if found, or empty if not.
     */
    public Optional<SectorTemplate> getTemplateByName(String name) {
        // Return an Optional instead of throwing an exception
        return Optional.ofNullable(templatesByName.get(name));
    }
}

