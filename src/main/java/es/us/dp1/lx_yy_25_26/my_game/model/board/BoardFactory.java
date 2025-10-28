package es.us.dp1.lx_yy_25_26.my_game.model.board;

import java.util.ArrayList;
import java.util.List;

/**
 * Builds the standard 3×3 board layout
 */
final class BoardFactory {
    private BoardFactory() {}

    static void buildStandardInto(Board board) {
        List<SectorTemplate> all = SectorTemplateLoader.loadAll();

        SectorTemplate triPrime = null;
        List<SectorTemplate> others = new ArrayList<>();

        for (SectorTemplate t : all) {
            if ("TRI_PRIME".equalsIgnoreCase(t.name())) triPrime = t;
            else others.add(t);
        }

        if (triPrime == null) throw new IllegalStateException("TRI_PRIME template missing");

        // Place 9 sectors
        int outerIndex = 0;
        for (int i = 0; i < 9; i++) {
            SectorTemplate tpl = (i == 4) ? triPrime : others.get(outerIndex++);
            board.installSector(i, tpl);
        }

        board.wireCrossSectorEdges();
    }
}
