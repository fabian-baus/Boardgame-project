package es.us.dp1.lx_yy_25_26.my_game.services;

import es.us.dp1.lx_yy_25_26.my_game.api.dto.MatchDto;
import es.us.dp1.lx_yy_25_26.my_game.api.dto.PlacingDto;
import es.us.dp1.lx_yy_25_26.my_game.api.dto.SectorSelectionDto;
import es.us.dp1.lx_yy_25_26.my_game.entities.BoardSector;
import es.us.dp1.lx_yy_25_26.my_game.entities.GamePlayer;
import es.us.dp1.lx_yy_25_26.my_game.exceptions.AccessDeniedException;
import es.us.dp1.lx_yy_25_26.my_game.exceptions.ResourceNotFoundException;
import es.us.dp1.lx_yy_25_26.my_game.entities.Match;
import es.us.dp1.lx_yy_25_26.my_game.model.game.CommandType;
import es.us.dp1.lx_yy_25_26.my_game.model.game.GamePhase;
import es.us.dp1.lx_yy_25_26.my_game.repositories.GamePlayerRepository;
import es.us.dp1.lx_yy_25_26.my_game.repositories.MatchRepository;
import es.us.dp1.lx_yy_25_26.my_game.services.strategies.CommandExecution;
import es.us.dp1.lx_yy_25_26.my_game.states.MatchState;
import es.us.dp1.lx_yy_25_26.my_game.states.MatchStateFactory;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import es.us.dp1.lx_yy_25_26.my_game.user.UserService;

import org.jpatterns.gof.StrategyPattern;
import org.jpatterns.jee.ModelViewController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@StrategyPattern.Context
@ModelViewController.Model
public class MatchService {
    private static final Logger log = LoggerFactory.getLogger(MatchService.class);
    private final MatchRepository matchRepository;
    private final BoardService boardService;
    private final GamePlayerRepository gamePlayerRepository;
    private final UserService userService;
    @StrategyPattern.StrategyField
    private final Map<CommandType, CommandExecution> commandStrategies;


    @Autowired
    public MatchService(MatchRepository matchRepository, BoardService boardService,
                        GamePlayerRepository gamePlayerRepository, UserService userService, List<CommandExecution> commandStrategies) {
        this.matchRepository = matchRepository;
        this.boardService = boardService;
        this.gamePlayerRepository = gamePlayerRepository;
        this.userService = userService;
        this.commandStrategies = commandStrategies.stream()
            .collect(Collectors.toMap(CommandExecution::getCommandType, commandStrategie -> commandStrategie));
    }

    @Transactional(readOnly = true)
    public List<Match> getAllMatches() {
        return matchRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Match> getMatchesByName(String namepatterm) {
        return matchRepository.findAll();
    }

    @Transactional
    public Match save(Match m) {
        matchRepository.save(m);
        return m;
    }

    @Transactional
    public void joinMatch(String username, int matchId, String password) {
        Match match = matchRepository.findById(matchId).orElseThrow(() -> new ResourceNotFoundException("match not found"));
        User user = userService.findUser(username);

        MatchState state = getState(match);
        state.join(match, user, password);

        log.info("User {} joined match {}", username, match.getName());
    }

    @Transactional
    public void exitGame(int id, String username) {
        Match m = getMatchAsPlayerById(id, username);
        User u = userService.findUser(username);
        MatchState state = getState(m);
        state.leave(m, u);

        log.info("User {} left match {}", username, m.getName());
    }

    @Transactional
    public void removePlayer(String requestor, int matchId, User player) {
        Match m = getMatchAsPlayerById(matchId, requestor);
        User host = userService.findUser(requestor);

        MatchState state = getState(m);
        state.removePlayer(m, player, host);

        log.info("User {} was removed from match {} by {}", player.getUsername(), m.getName(), requestor);
    }
    @Transactional()
    public Match joinMatchAsViewer(int matchId, String username, String password) {
        Match match = matchRepository.findById(matchId).orElseThrow(() -> new ResourceNotFoundException("match not found"));
        User user = userService.findUser(username);

        if (match.checkIfPlayerInMatch(username)){
            throw new AccessDeniedException("You are not allowed to view a match you are playing in");
        }
        if (match.getPhase().equals(GamePhase.LOBBY)) throw new AccessDeniedException("Match has not started yet");
        if (match.checkIfUserIsViewer(user)) return match;
        if (match.getPassword() == null || password.equals(match.getPassword())){
            match.addViewer(user);
            log.info("User {} joined match {} as viewer", username, match.getName());
            return match;
        } else {
            throw new AccessDeniedException("Incorrect password");
        }
    }


    @Transactional(readOnly = true)
    public Match getMatchWithoutAuthenticationById(int id) {
        Optional<Match> m = matchRepository.findById(id);
        if (m.isPresent()) {
            return m.get();
        } else {
            throw new ResourceNotFoundException("Match does not exist");
        }
    }

    @Transactional(readOnly = true)
    public Match getMatchAsPlayerById(int id, String requestor) {
        Optional<Match> m = matchRepository.findById(id);
        if (m.isPresent() &&  m.get().checkIfPlayerInMatch(requestor)) {
            return m.get();
        } else if (m.isEmpty()) {
            throw new ResourceNotFoundException("Match does not exist");
        } else {
            throw new AccessDeniedException("You are not in this match");
        }
    }

    @Transactional(readOnly = true)
    public List<Match> getMatchByStatus(String status) {
        List<Match> matches = matchRepository.findAll();
        if (status != null) {
            switch (status) {
                case "finished" -> {
                    return matches.stream().filter(match -> match.getFinish() != null).toList();
                }
                case "waiting" -> {
                    return matches.stream().filter(match -> match.getStart() == null).toList();
                }
                case "playing" -> {
                    return matches.stream().filter(match -> match.getStart() != null && match.getFinish() == null).toList();
                }
            }
        }
        return matches;
    }

    @Transactional
    public void delete(Match match, String requester) {
        if (match.getCreator().getUsername().equals(requester)) {
            matchRepository.deleteById(match.getId());
            log.info("User {} deleted match {}", requester, match.getName());
        }
        else throw new  AccessDeniedException("You are not the host of this match");
    }

    @Transactional
    public Match createMatch(String creator, String name, String password) {
        User creatorUser = userService.findUser(creator);

        Match match = new Match();
        match.setName(name);
        match.setPhase(GamePhase.LOBBY);
        match.setPassword(password);
        match.setCreator(creatorUser);
        match.addPlayer(creatorUser);
        log.info("User {} created match {}", creator, name);
        return matchRepository.save(match);
    }

    @Transactional
    public Match startMatch(int matchId, String username) {
        Match match = matchRepository.findById(matchId)
            .orElseThrow(() -> new RuntimeException("Match not found"));

        MatchState state = getState(match);
        state.startMatch(match, username, boardService);
        log.info("Match {} was started by host", match.getName());
        return matchRepository.save(match);
    }

    @Transactional(readOnly = true)
    public MatchDto get(int matchId) {
        Match match = matchRepository.findById(matchId)
            .orElseThrow(() -> new ResourceNotFoundException("Match not found"));
        return toDto(match);
    }

    @Transactional
    public MatchDto submitPlan(int matchId, int playerId, List<CommandType> commands) {
        User u =  userService.findUser(playerId);
        Match match = getMatchAsPlayerById(matchId, u.getUsername());

        MatchState state = getState(match);
        state.submitPlan(match, playerId, commands);
        log.info("User {} submitted plan for match {}", u.getUsername(), match.getName());
        return toDto(match);
    }

    @Transactional
    public MatchDto submitInitialPlacement(int matchId, PlacingDto placingDto, String username) {
        Match match = getMatchAsPlayerById(matchId, username);
        User user = userService.findUser(username);

        MatchState state = getState(match);
        Match m = state.submitInitialPlacement(match, placingDto, user, boardService);
        log.info("User {} submitted placing for match {}", username, match.getName());
        return toDto(m);
    }


    @Transactional
    @SuppressWarnings("unchecked")
    public  <T> MatchDto executeStrategy(int matchId, T payload, String username, CommandType commandType) {
        Match match = getMatchAsPlayerById(matchId, username);
        User user = userService.findUser(username);

        MatchState state = getState(match);
        state.executeCommand(match, user, payload, commandType, commandStrategies, boardService);
        if (match.getPhase() == GamePhase.EXPLOIT_SUSTAIN) {
            processSustain(matchId);
        }
        log.info("User {} executed command for match {} in phase {}", username, match.getName(), match.getPhase());
        return toDto(match);
    }

    @Transactional
    public MatchDto skipPerformStep(int matchId, String username) {
        Match match = matchRepository.findById(matchId)
            .orElseThrow(() -> new ResourceNotFoundException("Match not found"));
        User user = userService.findUser(username);


        MatchState state = getState(match);
        state.skipTurn(match, user);

        if (match.getPhase() == GamePhase.EXPLOIT_SUSTAIN) {
            processSustain(matchId);
        }
        log.info("User {} skipped step for match {}", username, match.getName());
        return toDto(match);
    }


    @Transactional
    public MatchDto processSustain(int matchId) {
        Match match = matchRepository.findById(matchId)
            .orElseThrow(() -> new ResourceNotFoundException("Match not found"));

        MatchState state = getState(match);
        boolean gameEndsEarly = state.processSustain(match, boardService);
        if (gameEndsEarly) processFinalScoring(match);
        log.info("Match {} proceeded to sustain phase", match.getName());
        return toDto(match);
    }

    @Transactional
    public MatchDto submitSectorSelection(int matchId, SectorSelectionDto selectionDto, String username) {
        Match match = matchRepository.findById(matchId)
            .orElseThrow(() -> new ResourceNotFoundException("Match not found"));
        User user = userService.findUser(username);

        MatchState state = getState(match);
        state.submitSectorSelection(match, selectionDto, user);
        log.info("User {} submitted sector selection for match {}", username, match.getName());
        return toDto(match);
    }

    @Transactional
    public MatchDto processScoreAndNextRound(int matchId, String username) {
        Match match = matchRepository.findById(matchId)
            .orElseThrow(() -> new ResourceNotFoundException("Match not found"));
        User user = userService.findUser(username);

        MatchState state = getState(match);
        boolean isGameOver = state.processScoreAndNextRound(match, user, boardService);
        if (isGameOver){
            processFinalScoring(match);
        }
        return toDto(match);
    }

    private void processFinalScoring(Match match) {
        if (match.getPhase() == GamePhase.FINISHED) return;

        for (BoardSector sector : match.getSectors()) {
            for (GamePlayer player : match.getPlayers()) {
                int vp = boardService.scoreSector(sector, player, true);
                player.setScore(player.getScore() + vp);
            }
        }

        match.setPhase(GamePhase.FINISHED);
        match.setFinish(LocalDateTime.now());
        int highestScore = 0;
        List<GamePlayer> players = match.getPlayers();
        for (GamePlayer player : players) {
            highestScore = Math.max(highestScore, player.getScore());
        }
        for (GamePlayer player : players) {
            if (player.getScore() == highestScore) {
                player.setWinner(true);
            }
        }
        log.info("Match {} finished scoring", match.getName());
    }

    @Transactional
    public MatchDto exploit(int matchId) {
        Match match = matchRepository.findById(matchId)
            .orElseThrow(() -> new ResourceNotFoundException("Match not found"));

        throw new UnsupportedOperationException("Use phase-specific methods (processSustain, submitSectorSelection, processScoreAndNextRound)");
    }


    private MatchDto toDto(Match match) {

        Map<String, Integer> score = new HashMap<>();
        for (var entry : match.getPlayers()) {
            score.put(entry.getUser().getUsername(), entry.getScore());
        }

        List<String> players = new ArrayList<>();
        for (var pid : match.getPlayers()) {
            players.add(pid.toString());
        }

        return new MatchDto(
            match.getId(),
            match.getPhase(),
            match.getRound(),
            match.getStartPlayerIndex(),
            match.getId(),
            players,
            score
        );
    }

    private MatchState getState(Match match) {
        return MatchStateFactory.getState(match.getPhase());
    }
    @Transactional(readOnly = true)
    public int getCountOfPlayedMatches(int userId) {
        return matchRepository.countMatchByUserId(userId);
    }
}
