package es.us.dp1.lx_yy_25_26.my_game.webapp; // Check your package name (e.g., .webapp)

import es.us.dp1.lx_yy_25_26.my_game.model.board.SectorTemplate;
import es.us.dp1.lx_yy_25_26.my_game.model.board.SectorTemplateService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Optional; // Import Optional

@RestController
@RequestMapping("/api/v1/sector-templates")
public class SectorTemplateController {

    private final SectorTemplateService sectorTemplateService;

    public SectorTemplateController(SectorTemplateService sectorTemplateService) {
        this.sectorTemplateService = sectorTemplateService;
    }

    @GetMapping
    public ResponseEntity<List<SectorTemplate>> getAllSectorTemplates() {
        return ResponseEntity.ok(sectorTemplateService.getAllTemplates());
    }

    @GetMapping("/{name}")
    public ResponseEntity<SectorTemplate> getSectorTemplate(@PathVariable String name) {
        // Use the new Optional-based method
        Optional<SectorTemplate> templateOpt = sectorTemplateService.getTemplateByName(name);

        // This is the standard Spring way to handle an Optional
        // If present, return 200 OK with the body
        // If empty, return 404 Not Found
        return templateOpt
                .map(template -> ResponseEntity.ok(template))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
