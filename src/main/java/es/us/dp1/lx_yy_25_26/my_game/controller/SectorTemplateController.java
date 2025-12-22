package es.us.dp1.lx_yy_25_26.my_game.controller; // Check your package name (e.g., .webapp)

import es.us.dp1.lx_yy_25_26.my_game.api.dto.SectorDto;
import es.us.dp1.lx_yy_25_26.my_game.entities.BoardSector;
import es.us.dp1.lx_yy_25_26.my_game.model.board.SectorTemplate;
import es.us.dp1.lx_yy_25_26.my_game.services.BoardService;
import es.us.dp1.lx_yy_25_26.my_game.services.SectorTemplateService;
import org.jpatterns.jee.ModelViewController;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Optional; // Import Optional

@RestController
@RequestMapping("/api/v1/sector-templates")
@ModelViewController.Controller
public class SectorTemplateController {

    private final SectorTemplateService sectorTemplateService;
    private final BoardService boardService;

    public SectorTemplateController(SectorTemplateService sectorTemplateService, BoardService boardService) {
        this.sectorTemplateService = sectorTemplateService;
        this.boardService = boardService;
    }

    @GetMapping
    public ResponseEntity<List<SectorTemplate>> getAllSectorTemplates() {
        return ResponseEntity.ok(sectorTemplateService.getAllTemplates());
    }

    @GetMapping("/sectors/{id}")
    public ResponseEntity<SectorDto> getSectorTemplateById(@PathVariable int id) {
        return ResponseEntity.ok(boardService.getMatchSectorOrdering(id, new SectorDto()));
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
