package es.us.dp1.lx_yy_25_26.my_game.api.dto;

import java.util.ArrayList;
import java.util.HashMap;

public record ExploreDto(int finalHexId,
                         int finalFleetShips,
                         HashMap<Integer, Integer> pathStates,
                         ArrayList<Integer> path) {}
