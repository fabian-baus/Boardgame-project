package es.us.dp1.lx_yy_25_26.my_game.api.dto;

import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
public class GlobalStatisticsDto {
    private Integer totalGamesPlayed;
    private Integer activePlayers;
    private Double avgGameDurationMins;

    private String mostPlayedCard;
    private String mostContestedSector;

    private List<ColorWinRateDto> colorWinRates;
    private List<TopPlayerDto> topPlayers;

    @Getter
    @Setter
    public static class ColorWinRateDto {
        private String color;
        private Double winRate;
    }

    @Getter
    @Setter
    public static class TopPlayerDto {
        private Integer rank;
        private String username;
        private Integer wins;
        private Integer points;
    }
}
