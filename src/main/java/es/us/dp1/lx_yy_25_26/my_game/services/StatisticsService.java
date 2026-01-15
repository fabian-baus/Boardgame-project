package es.us.dp1.lx_yy_25_26.my_game.services;

import es.us.dp1.lx_yy_25_26.my_game.api.dto.GlobalStatisticsDto;
import es.us.dp1.lx_yy_25_26.my_game.api.dto.PersonalStatisticsDto;
import es.us.dp1.lx_yy_25_26.my_game.repositories.GamePlayerRepository;
import es.us.dp1.lx_yy_25_26.my_game.repositories.MatchRepository;
import es.us.dp1.lx_yy_25_26.my_game.repositories.returnTypes.GamePlayer.GlobalColourStatistics;
import es.us.dp1.lx_yy_25_26.my_game.repositories.returnTypes.GamePlayer.LeaderboardEntry;
import es.us.dp1.lx_yy_25_26.my_game.repositories.returnTypes.GamePlayer.UserActivity;
import es.us.dp1.lx_yy_25_26.my_game.repositories.returnTypes.GamePlayer.UserColourStatistics;
import org.jpatterns.jee.ModelViewController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Service
@ModelViewController.Model
public class StatisticsService {

    private final MatchRepository matchRepository;
    private final GamePlayerRepository gamePlayerRepository;

    @Autowired
    public StatisticsService(MatchRepository matchRepository, GamePlayerRepository gamePlayerRepository) {
        this.matchRepository = matchRepository;
        this.gamePlayerRepository = gamePlayerRepository;
    }

    @Transactional(readOnly = true)
    public PersonalStatisticsDto getPersonalStatistics(int userId) {
        PersonalStatisticsDto stats = new PersonalStatisticsDto();

        int totalGames = matchRepository.countMatchByUserId(userId);
        int totalWins = gamePlayerRepository.countUserWinnings(userId);
        stats.setTotalGames(totalGames);
        stats.setTotalWins(totalWins);
        stats.setWinRate(totalGames > 0 ? (double) Math.round((double) totalWins / totalGames * 1000) / 10 : 0.0);

        Long totalSeconds = matchRepository.getUserTotalPlayTimeSeconds(userId);
        Double avgSeconds = matchRepository.getUserAvgGameDurationSeconds(userId);
        Long fastestWinSeconds = matchRepository.getUserFastestWinSeconds(userId);

        double totalSecVal = totalSeconds != null ? totalSeconds : 0.0;
        double avgSecVal = avgSeconds != null ? avgSeconds : 0.0;
        double fastWinVal = fastestWinSeconds != null ? fastestWinSeconds : 0.0;

        stats.setTotalPlayTimeHours(Math.round(totalSecVal / 3600.0 * 10) / 10.0);
        stats.setAvgGameDurationMins(Math.round(avgSecVal / 60.0 * 10) / 10.0);
        stats.setFastestWinMins(Math.round(fastWinVal / 60.0 * 10) / 10.0);


        Integer maxScore = gamePlayerRepository.findMaxScoreByUserId(userId);
        Double avgScore = gamePlayerRepository.findAvgScoreByUserId(userId);

        stats.setHighestScore(maxScore != null ? maxScore : 0);
        stats.setEfficiencyRating(avgScore != null ? Math.round(avgScore * 10) / 10.0 : 0.0);

        List<String> nemesises = matchRepository.findNemesis(userId);
        stats.setNemesis(!nemesises.isEmpty() ? nemesises.get(0) : "None");

        List<UserColourStatistics> colorStats = gamePlayerRepository.findFavoriteColorByUserId(userId);
        stats.setFavoriteColor(colorStats.isEmpty() ? "None" : colorStats.get(0).getColour().toString());

        List<PersonalStatisticsDto.WeeklyActivityDto> weeklyData = new ArrayList<>();
        for (int i = 0; i <= 7; i++) {
            PersonalStatisticsDto.WeeklyActivityDto dto = new PersonalStatisticsDto.WeeklyActivityDto();
            dto.setWeek("W"+i);
            dto.setPlayed(0);
            dto.setWon(0);
            weeklyData.add(dto);
        }

        LocalDateTime sevenWeeksAgo = LocalDateTime.now().minusWeeks(7).minusDays(1);
        List<UserActivity> activityLogs = gamePlayerRepository.findUserActivityAfter(userId, sevenWeeksAgo);

        LocalDateTime now = LocalDateTime.now();

        for (UserActivity log : activityLogs) {
            LocalDateTime finishDate = log.getFinishDate();
            boolean isWin = log.getIsWinner();

            int weeksAgo = (int) ChronoUnit.WEEKS.between(finishDate, now);

            if (weeksAgo >= 0 && weeksAgo <= 7) {
                PersonalStatisticsDto.WeeklyActivityDto bucket = weeklyData.get(weeksAgo);
                bucket.setPlayed(bucket.getPlayed() + 1);
                if (isWin) {
                    bucket.setWon(bucket.getWon() + 1);
                }
            }
        }

        stats.setWeeklyActivity(weeklyData);
        int closeCalls = gamePlayerRepository.countCloseCalls(userId);
        double result = Math.round(
            (closeCalls / (totalWins > 0 ? (double) totalWins : 1.0)) * 1000
        ) / 1000.0 * 100;
        stats.setCloseCallRatio(result);
        return stats;
    }

    @Transactional(readOnly = true)
    public GlobalStatisticsDto getGlobalStatistics(int page) {
        GlobalStatisticsDto stats = new GlobalStatisticsDto();

        stats.setTotalGamesPlayed((int) matchRepository.count());
        stats.setActivePlayers(matchRepository.countActivePlayers());
        Double avgGlobalDuration = matchRepository.getGlobalAvgDurationSeconds();
        stats.setAvgGameDurationMins(avgGlobalDuration != null ? Math.round(avgGlobalDuration / 60.0) : 0.0);

        Pageable pageable = PageRequest.of(page, 5);
        Page<LeaderboardEntry> leadersPage = gamePlayerRepository.findGlobalLeaderboard(pageable);

        stats.setTopPlayers(getTopPlayerDtos(leadersPage.getContent()));
        stats.setCurrentPage(leadersPage.getNumber());
        stats.setTotalPages(leadersPage.getTotalPages());

        List<GlobalColourStatistics> colorStats = gamePlayerRepository.findGlobalColorStats();
        List<GlobalStatisticsDto.ColorWinRateDto> colorRates = new ArrayList<>();
        for (GlobalColourStatistics row : colorStats) {
            GlobalStatisticsDto.ColorWinRateDto dto = new GlobalStatisticsDto.ColorWinRateDto();
            dto.setColor(row.getColour().toString());
            long wins = row.getWins();
            long total = row.getTotal();
            dto.setWinRate(total > 0 ? (double) Math.round((double) wins / total * 100) : 0.0);
            colorRates.add(dto);
        }
        stats.setColorWinRates(colorRates);

        return stats;
    }

    private static List<GlobalStatisticsDto.TopPlayerDto> getTopPlayerDtos(List<LeaderboardEntry> leaders) {
        List<GlobalStatisticsDto.TopPlayerDto> topPlayers = new ArrayList<>();

        for (LeaderboardEntry entry : leaders) {
            GlobalStatisticsDto.TopPlayerDto p = new GlobalStatisticsDto.TopPlayerDto();
            p.setUsername(entry.getUsername());
            p.setWins(entry.getWins().intValue());
            p.setPoints(entry.getPoints().intValue());
            topPlayers.add(p);
        }
        return topPlayers;
    }
}
