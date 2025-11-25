package es.us.dp1.lx_yy_25_26.my_game.model.board;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

// Converted from record to class for wider compatibility
public class SectorTemplate {

    private final String name;
    private final boolean flippable;
    private final List<HexDef> hexes;

    @JsonCreator // Tells Jackson to use this constructor for deserialization
    public SectorTemplate(
        @JsonProperty("name") String name,
        @JsonProperty("flippable") boolean flippable,
        @JsonProperty("hexes") List<HexDef> hexes
    ) {
        this.name = name;
        this.flippable = flippable;
        this.hexes = hexes;
    }

    // Standard getters
    public String getName() { return name; }
    public boolean isFlippable() { return flippable; }
    public List<HexDef> getHexes() { return hexes; }


    // --- Inner class for HexDef ---
    public static class HexDef {
        private final int x;
        private final int y;
        private final int level;

        @JsonCreator
        public HexDef(
            @JsonProperty("x") int x,
            @JsonProperty("y") int y,
            @JsonProperty("level") int level
        ) {
            this.x = x;
            this.y = y;
            this.level = level;
        }

        public int getX() { return x; }
        public int getY() { return y; }
        public int getLevel() { return level; }

    }
}
