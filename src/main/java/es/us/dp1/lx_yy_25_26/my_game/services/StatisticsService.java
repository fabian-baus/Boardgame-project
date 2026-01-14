package es.us.dp1.lx_yy_25_26.my_game.services;

import es.us.dp1.lx_yy_25_26.my_game.api.dto.GlobalStatisticsDto;
import es.us.dp1.lx_yy_25_26.my_game.api.dto.PersonalStatisticsDto;
import es.us.dp1.lx_yy_25_26.my_game.entities.Match;
import es.us.dp1.lx_yy_25_26.my_game.model.game.Colour;
import es.us.dp1.lx_yy_25_26.my_game.model.game.CommandType;
import es.us.dp1.lx_yy_25_26.my_game.repositories.GamePlayerRepository;
import es.us.dp1.lx_yy_25_26.my_game.repositories.MatchRepository;
import es.us.dp1.lx_yy_25_26.my_game.user.UserService;
import org.jpatterns.jee.ModelViewController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@ModelViewController.Model
public class StatisticsService {

    private final MatchRepository matchRepository;
    private final GamePlayerRepository gamePlayerRepository;
    private final UserService userService;

    @Autowired
    public StatisticsService(MatchRepository matchRepository, GamePlayerRepository gamePlayerRepository, UserService userService) {
        this.matchRepository = matchRepository;
        this.gamePlayerRepository = gamePlayerRepository;
        this.userService = userService;
    }

    @Transactional(readOnly = true)
    public PersonalStatisticsDto getPersonalStatistics(int userId) {
        PersonalStatisticsDto stats = new PersonalStatisticsDto();

        int totalGames = matchRepository.countMatchByUserId(userId);
        int totalWins = gamePlayerRepository.countUserWinnings(userId);
        stats.setTotalGames(totalGames);
        stats.setTotalWins(totalWins);
        stats.setWinRate(totalGames > 0 ? (double) Math.round((double) totalWins / totalGames * 1000) / 10 : 0.0);

        List<Match> matches = matchRepository.findFinishedMatchesByUserId(userId);
        long totalSeconds = 0;
        long minSeconds = Long.MAX_VALUE;
        int maxScore = 0;

        for (Match m : matches) {
            long duration = ChronoUnit.SECONDS.between(m.getStart(), m.getFinish());
            totalSeconds += duration;
            if (m.getGameplayer(userService.findUser(userId)).isWinner()) {
                if (duration < minSeconds) minSeconds = duration;
            }
        }

        stats.setTotalPlayTimeHours(Math.round(totalSeconds / 3600.0 * 10) / 10.0);
        stats.setAvgGameDurationMins(matches.isEmpty() ? 0.0 : Math.round(totalSeconds / 60.0 / matches.size()));
        stats.setFastestWinMins(minSeconds == Long.MAX_VALUE ? 0.0 : Math.round(minSeconds / 60.0));

        List<Object[]> scoreRounds = gamePlayerRepository.findScoreAndRoundsByUserId(userId);
        double totalEfficiency = 0;

        for (Object[] row : scoreRounds) {
            int score = (Integer) row[0];
            int round = (Integer) row[1];
            if (score > maxScore) maxScore = score;
            totalEfficiency += (round > 0 ? (double) score / round : 0);
        }

        stats.setHighestScore(maxScore);
        stats.setEfficiencyRating(scoreRounds.isEmpty() ? 0.0 : Math.round(totalEfficiency / scoreRounds.size() * 10) / 10.0);

        List<String> killers = matchRepository.findOpponentsWhoBeatUser(userId);
        stats.setNemesis(killers.isEmpty() ? "None" :
            killers.stream()
                .collect(Collectors.groupingBy(s -> s, Collectors.counting()))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .get()
                .getKey()
        );

        List<Object[]> colorStats = gamePlayerRepository.findFavoriteColorByUserId(userId);
        stats.setFavoriteColor(colorStats.isEmpty() ? "None" : ((Colour) colorStats.get(0)[0]).toString());

        stats.setWeeklyActivity(new ArrayList<>());

        return stats;
    }

    @Transactional(readOnly = true)
    public GlobalStatisticsDto getGlobalStatistics() {
        GlobalStatisticsDto stats = new GlobalStatisticsDto();

        stats.setTotalGamesPlayed(matchRepository.findAll().size());
        stats.setActivePlayers(matchRepository.countActivePlayers());

        List<Match> allMatches = matchRepository.findAllFinishedMatches();
        long totalSeconds = allMatches.stream()
            .mapToLong(m -> ChronoUnit.SECONDS.between(m.getStart(), m.getFinish()))
            .sum();

        stats.setAvgGameDurationMins(allMatches.isEmpty() ? 0.0 : Math.round(totalSeconds / 60.0 / allMatches.size()));

        List<Object[]> cardStats = gamePlayerRepository.findMostPlayedCardGlobal();
        stats.setMostPlayedCard(cardStats.isEmpty() ? "None" : ((CommandType) cardStats.get(0)[0]).toString());

        List<Object[]> leaders = gamePlayerRepository.findGlobalLeaderboard();
        List<GlobalStatisticsDto.TopPlayerDto> topPlayers = new ArrayList<>();
        int limit = Math.min(leaders.size(), 5);

        for (int i = 0; i < limit; i++) {
            GlobalStatisticsDto.TopPlayerDto p = new GlobalStatisticsDto.TopPlayerDto();
            p.setRank(i + 1);
            p.setUsername((String) leaders.get(i)[0]);
            p.setWins(((Long) leaders.get(i)[1]).intValue());
            p.setPoints(((Long) leaders.get(i)[2]).intValue());
            topPlayers.add(p);
        }

        stats.setTopPlayers(topPlayers);

        List<Object[]> colorStats = gamePlayerRepository.findGlobalColorStats();
        List<GlobalStatisticsDto.ColorWinRateDto> colorRates = new ArrayList<>();

        for (Object[] row : colorStats) {
            GlobalStatisticsDto.ColorWinRateDto dto = new GlobalStatisticsDto.ColorWinRateDto();
            dto.setColor(((Colour) row[0]).toString());
            long wins = (Long) row[1];
            long total = (Long) row[2];
            dto.setWinRate(total > 0 ? (double) Math.round((double) wins / total * 100) : 0.0);
            colorRates.add(dto);
        }

        stats.setColorWinRates(colorRates);

        return stats;
    }
}
