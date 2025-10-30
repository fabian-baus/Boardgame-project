package es.us.dp1.lx_yy_25_26.my_game.model.board;

import es.us.dp1.lx_yy_25_26.my_game.model.player.PlayerId;

import java.util.List;

/**
 * Represents the full game board consisting of all sectors and hexes.
 * Handles setup and player initialization.
 */
public class Board {

    private int installedSectors = 0;
    private boolean wired = false;

    public void initializeBoard() {
        BoardFactory.populateStandardLayout(this);
    }

    public void placeStartingPositions(List<PlayerId> players) {
        //TODO
    }

    void installSector(int sectorIndex, SectorTemplate tpl) {
        installedSectors++;
    }

    void wireCrossSectorEdges() {
        wired = true;
    }

}
