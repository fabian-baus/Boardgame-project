package es.us.dp1.lx_yy_25_26.my_game.api.dto;
import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
public class PersonalStatisticsDto {
    private Integer totalGames;
    private Integer totalWins;
    private Double winRate;

    private Double totalPlayTimeHours;
    private Double avgGameDurationMins;
    private Double fastestWinMins;

    private Integer highestScore;
    private Double efficiencyRating;

    private String nemesis;
    private String favoriteColor;
    private Double closeCallRatio;

    private List<WeeklyActivityDto> weeklyActivity;

    @Getter
    @Setter
    public static class WeeklyActivityDto {
        private String week;
        private Integer played;
        private Integer won;
    }
}
