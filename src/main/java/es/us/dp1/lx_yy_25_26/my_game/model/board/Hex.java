package es.us.dp1.lx_yy_25_26.my_game.model.board;


import java.util.Arrays;

/**
 * Represents a single hex on the board.
 * Each hex has a system level and may be connected to neighbors.
 */
public final class Hex {
    public final int id;
    public SystemLevel system;
    public String owner;
    public int ships;
    public final int[] neighbors = new int[6];

    public Hex(int id) { this.id = id; Arrays.fill(neighbors, -1); }
}


