package es.us.dp1.lx_yy_25_26.my_game.model.board;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

final class BoardFactory {
    private BoardFactory() {}

    /**
     * Populates the board with the standard 9-sector layout.
     *
     * This layout fixes three sectors:
     * - left-middle, middle (tri-prime), right-middle
     *
     * The remaining 6 sectors are randomly assigned from all other
     * available templates.
     *
     * @param board The Board instance to populate.
     * @throws IllegalStateException If "TRI_PRIME" is missing or there
     * are not enough templates (9 total) to build the board.
     */
    static void populateStandardLayout(Board board) {
        List<SectorTemplate> allTemplates = SectorTemplateLoader.loadAll();

        // 1. Find TRI_PRIME and separate all other templates
        SectorTemplate triPrimeTpl = null;
        List<SectorTemplate> otherTemplates = new ArrayList<>();

        for (SectorTemplate t : allTemplates) {
            if ("TRI_PRIME".equalsIgnoreCase(t.getName())) {
                triPrimeTpl = t;
            } else {
                otherTemplates.add(t);
            }
        }

        // Validate
        if (triPrimeTpl == null) {
            throw new IllegalStateException("TRI_PRIME template missing");
        }
        if (otherTemplates.size() < 8) {
            throw new IllegalStateException(
                "Not enough non-TRI_PRIME templates. Need 8, found " + otherTemplates.size());
        }

        SectorTemplate rightMiddleTpl = otherTemplates.remove(4);
        SectorTemplate leftMiddleTpl = otherTemplates.remove(3);
        
        // Shuffle the rest
        Collections.shuffle(otherTemplates);

        // 5. Install all 9 sectors
        int randomIndex = 0;
        for (int i = 0; i < 9; i++) {
            SectorTemplate templateToInstall;

            if (i == 3) { // Left-Middle (Fixed)
                templateToInstall = leftMiddleTpl;
            } else if (i == 4) { // Middle (Fixed)
                templateToInstall = triPrimeTpl;
            } else if (i == 5) { // Right-Middle (Fixed)
                templateToInstall = rightMiddleTpl;
            } else {
                // All others
                templateToInstall = otherTemplates.get(randomIndex++);
            }
            
            board.installSector(i, templateToInstall);
        }

        board.wireCrossSectorEdges();
    }
}