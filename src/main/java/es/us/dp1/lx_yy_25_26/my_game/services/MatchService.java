package es.us.dp1.lx_yy_25_26.my_game.services;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import es.us.dp1.lx_yy_25_26.my_game.api.dto.MatchDto;
import es.us.dp1.lx_yy_25_26.my_game.api.dto.PlacingDto;
import es.us.dp1.lx_yy_25_26.my_game.api.dto.SectorSelectionDto;
import es.us.dp1.lx_yy_25_26.my_game.entities.BoardSector;
import es.us.dp1.lx_yy_25_26.my_game.entities.GamePlayer;
import es.us.dp1.lx_yy_25_26.my_game.entities.Match;
import static es.us.dp1.lx_yy_25_26.my_game.entities.Match.COMMAND_COUNT;
import static es.us.dp1.lx_yy_25_26.my_game.entities.Match.MAX_PLAYERS;
import es.us.dp1.lx_yy_25_26.my_game.exceptions.AccessDeniedException;
import es.us.dp1.lx_yy_25_26.my_game.exceptions.ResourceNotFoundException;
import es.us.dp1.lx_yy_25_26.my_game.model.game.CommandType;
import es.us.dp1.lx_yy_25_26.my_game.model.game.GamePhase;
import es.us.dp1.lx_yy_25_26.my_game.repositories.GamePlayerRepository;
import es.us.dp1.lx_yy_25_26.my_game.repositories.MatchRepository;
import es.us.dp1.lx_yy_25_26.my_game.services.bot.BotService;
import es.us.dp1.lx_yy_25_26.my_game.services.engine.GameEngineService;
import es.us.dp1.lx_yy_25_26.my_game.services.rules.CommandExecution;
import es.us.dp1.lx_yy_25_26.my_game.states.MatchState;
import es.us.dp1.lx_yy_25_26.my_game.states.MatchStateFactory;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import es.us.dp1.lx_yy_25_26.my_game.user.UserService;

import org.jpatterns.gof.StrategyPattern;
import org.jpatterns.jee.ModelViewController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import es.us.dp1.lx_yy_25_26.my_game.entities.Board;





@Service
@StrategyPattern.Context
@ModelViewController.Model
public class MatchService {
    private final MatchRepository matchRepository;
    private final BoardService boardService;
    private final GamePlayerRepository gamePlayerRepository;
    private final UserService userService;
    @StrategyPattern.StrategyField
    private final FriendService friendService;
    private final GameEngineService gameEngineService;
    private final Map<CommandType, CommandExecution> commandStrategies;


    @Autowired
    public MatchService(MatchRepository matchRepository, BoardService boardService,
                        GamePlayerRepository gamePlayerRepository, UserService userService, List<CommandExecution> commandStrategies, FriendService friendService, GameEngineService gameEngineService) {
        this.matchRepository = matchRepository;
        this.boardService = boardService;
        this.gamePlayerRepository = gamePlayerRepository;
        this.userService = userService;
        this.friendService = friendService;
        this.gameEngineService = gameEngineService;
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
    }

    @Transactional
    public void addBotOrFriend(String username, int matchId, int playerId) {
        Match match = matchRepository.findById(matchId).orElseThrow(() -> new ResourceNotFoundException("match not found"));
        User userToAdd = userService.findUser(playerId);
        // we only want to allow to add either bots or friends.
        if (!match.getCreator().getUsername().equals(username)) {
            throw new AccessDeniedException("Only the match creator can add players");
        } else if (match.getPlayers().size() >= MAX_PLAYERS) {
            throw new IllegalStateException("Match is full");
        } else if (!userToAdd.getIsBot() && !friendService.areFriends(username, userToAdd.getUsername())) {
            throw new IllegalArgumentException("You can only add bots or friends to the match");
        } else {
            match.addPlayer(userToAdd);
            matchRepository.save(match);
        }
    }

    @Transactional
    public void exitGame(int id, String username) {
        Match m = getMatchAsPlayerById(id, username);
        User u = userService.findUser(username);
        MatchState state = getState(m);
        state.leave(m, u);
    }

    @Transactional
    public void removePlayer(String requestor, int matchId, User player) {
        Match m = getMatchAsPlayerById(matchId, requestor);
        User host = userService.findUser(requestor);

        MatchState state = getState(m);
        state.removePlayer(m, player, host);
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
        if (match.getCreator().getUsername().equals(requester)) matchRepository.deleteById(match.getId());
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
        match.setBoard(new Board());
        return matchRepository.save(match);
    }

    @Transactional
    public Match startMatch(int matchId, String username) {
        Match match = matchRepository.findById(matchId)
            .orElseThrow(() -> new RuntimeException("Match not found"));

        MatchState state = getState(match);
        state.startMatch(match, username, boardService);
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
        return toDto(match);
    }

    @Transactional
    public MatchDto submitInitialPlacement(int matchId, PlacingDto placingDto, String username) {
        Match match = getMatchAsPlayerById(matchId, username);
        User user = userService.findUser(username);

        MatchState state = getState(match);
        Match m = state.submitInitialPlacement(match, placingDto, user, boardService);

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
        return toDto(match);
    }

    // @Transactional
    // public MatchDto skipPerformStep(int matchId, String username) {
    //     Match match = matchRepository.findById(matchId)
    //         .orElseThrow(() -> new ResourceNotFoundException("Match not found"));
    //     User user = userService.findUser(username);


        MatchState state = getState(match);
        state.skipTurn(match, user);

        if (match.getPhase() == GamePhase.EXPLOIT_SUSTAIN) {
            processSustain(matchId);
        }
        return toDto(match);
    }


    // @Transactional
    // public MatchDto processSustain(int matchId) {
    //     Match match = matchRepository.findById(matchId)
    //         .orElseThrow(() -> new ResourceNotFoundException("Match not found"));

        MatchState state = getState(match);
        boolean gameEndsEarly = state.processSustain(match, boardService);
        if (gameEndsEarly) processFinalScoring(match);
        return toDto(match);
    }

    @Transactional
    public MatchDto submitSectorSelection(int matchId, SectorSelectionDto selectionDto, String username) {
        Match match = matchRepository.findById(matchId)
            .orElseThrow(() -> new ResourceNotFoundException("Match not found"));
        User user = userService.findUser(username);

        MatchState state = getState(match);
        state.submitSectorSelection(match, selectionDto, user);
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
    }

    // @Transactional
    // public MatchDto exploit(int matchId) {
    //     Match match = matchRepository.findById(matchId)
    //         .orElseThrow(() -> new ResourceNotFoundException("Match not found"));

    //     throw new UnsupportedOperationException("Use phase-specific methods (processSustain, submitSectorSelection, processScoreAndNextRound)");
    // }


    // private MatchDto toDto(Match match) {

    //     Map<String, Integer> score = new HashMap<>();
    //     for (var entry : match.getPlayers()) {
    //         score.put(entry.getUser().toString(), entry.getScore());
    //     }

    //     List<String> players = new ArrayList<>();
    //     for (var pid : match.getPlayers()) {
    //         players.add(pid.toString());
    //     }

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
