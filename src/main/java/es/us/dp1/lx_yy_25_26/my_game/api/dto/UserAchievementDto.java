package es.us.dp1.lx_yy_25_26.my_game.api.dto;

import es.us.dp1.lx_yy_25_26.my_game.statistic.Metric;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserAchievementDto {

    private Integer achievementId;
    private String name;
    private String description;
    private String badgeImage;
    private Metric metric;
    private double threshold;

    private long progressValue;
    private boolean unlocked;
    private LocalDateTime unlockedAt;
}
