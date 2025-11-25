package es.us.dp1.lx_yy_25_26.my_game.model.board;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;


public final class SectorTemplateLoader {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    public SectorTemplateLoader() {
    }

    public static List<SectorTemplate> loadAll() {
        List<SectorTemplate> templates = new ArrayList<>();
        PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        Resource[] files = null;

        try {
            String searchPath = "classpath*:board/templates/*.json";
            files = resolver.getResources(searchPath);

            if (files.length == 0) {
                 System.err.println("!!! SectorTemplateLoader: No files found at " + searchPath);
            }

            for (var file : files) {
                try (InputStream in = file.getInputStream()) {
                    SectorTemplate template = MAPPER.readValue(in, SectorTemplate.class);
                    templates.add(template);
                }
            }
        } catch (Exception e) {
            throw new IllegalStateException("Failed to load sector templates");
        }

        return templates;
    }
}
