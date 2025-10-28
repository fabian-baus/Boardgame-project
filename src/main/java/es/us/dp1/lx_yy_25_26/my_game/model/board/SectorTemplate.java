package es.us.dp1.lx_yy_25_26.my_game.model.board;
import java.util.List;

/**
 * Loads sector templates from JSON files in the resources directory.
 */
public record SectorTemplate(
    String name,
    boolean rotatable,
    boolean flippable,
    List<HexDef> hexes,
    List<int[]> edges
) {
    public record HexDef(int localIndex, SystemLevel system) {}
}
