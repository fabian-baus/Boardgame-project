package es.us.dp1.lx_yy_25_26.my_game.model.board;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Loads all sector templates (JSON files) from /resources/board/templates.
 */
final class SectorTemplateLoader {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private SectorTemplateLoader() {
    }

    static List<SectorTemplate> loadAll() {
        List<SectorTemplate> templates = new ArrayList<>();

        try {
            var resolver = new PathMatchingResourcePatternResolver();
            var files = resolver.getResources("classpath:board/templates/*.json");

            for (var file : files) {
                try (InputStream in = file.getInputStream()) {
                    SectorTemplate template = MAPPER.readValue(in, SectorTemplate.class);
                    templates.add(template);
                }
            }
        } catch (Exception e) {
            throw new IllegalStateException("Failed to load sector templates from /board/templates", e);
        }

        return templates;
    }
}
