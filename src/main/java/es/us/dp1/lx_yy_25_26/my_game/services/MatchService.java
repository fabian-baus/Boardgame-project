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

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class MatchService {
    private final MatchRepository matchRepository;
    private final BoardService boardService;
    private final GamePlayerRepository gamePlayerRepository;
    private final UserService userService;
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
    }

    @Transactional
    public void exitGame(int id, String username) {
        Match m = getMatchById(id, username);
        User u = userService.findUser(username);
        MatchState state = getState(m);
        state.leave(m, u);
    }

    @Transactional
    public void removePlayer(String requestor, int matchId, User player) {
        Match m = getMatchById(matchId, requestor);
        User host = userService.findUser(requestor);

        MatchState state = getState(m);
        state.removePlayer(m, player, host);
    }
    @Transactional()
    public Match joinMatchAsViewer(int matchId, String username, String password) {
        Match match = matchRepository.findById(matchId).orElseThrow(() -> new ResourceNotFoundException("match not found"));
        User user = userService.findUser(username);

        if (checkIfPlayerInMatch(match, username)){
            throw new AccessDeniedException("You are not allowed to view a match you are playing in");
        }
        if (match.getPhase().equals(GamePhase.LOBBY)) throw new AccessDeniedException("Match has not started yet");
        if (match.getPassword() == null || password.equals(match.getPassword())){
            match.addViewer(user);
            return match;
        } else {
            throw new AccessDeniedException("Incorrect password");
        }
    }

    @Transactional(readOnly = true)
    public Match getMatchAsViewer(int matchId, String username) {
        Match match = matchRepository.findById(matchId).orElseThrow(() -> new ResourceNotFoundException("match not found"));
        User user = userService.findUser(username);

        if (match.checkIfUserIsViewer(user)){
            return match;
        } else {
            throw new AccessDeniedException("You are not a viewer of this match");
        }
    }

    @Transactional(readOnly = true)
    public Match getMatchById(int id, String requestor) {
        Optional<Match> m = matchRepository.findById(id);
        if (m.isPresent() &&  checkIfPlayerInMatch(m.get(), requestor)) {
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
        Match match = getMatchById(matchId, u.getUsername());

        MatchState state = getState(match);
        state.submitPlan(match, playerId, commands);
        return toDto(match);
    }

    @Transactional
    public MatchDto submitInitialPlacement(int matchId, PlacingDto placingDto, String username) {
        Match match = getMatchById(matchId, username);
        User user = userService.findUser(username);

        MatchState state = getState(match);
        Match m = state.submitInitialPlacement(match, placingDto, user, boardService);

        return toDto(m);
    }


    @Transactional
    @SuppressWarnings("unchecked")
    public  <T> MatchDto executeStrategy(int matchId, T payload, String username, CommandType commandType) {
        Match match = getMatchById(matchId, username);
        User user = userService.findUser(username);

        MatchState state = getState(match);
        state.executeCommand(match, user, payload, commandType, commandStrategies, boardService);
        if (match.getPhase() == GamePhase.EXPLOIT_SUSTAIN) {
            processSustain(matchId);
        }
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
        return toDto(match);
    }


    @Transactional
    public MatchDto processSustain(int matchId) {
        Match match = matchRepository.findById(matchId)
            .orElseThrow(() -> new ResourceNotFoundException("Match not found"));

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

    @Transactional
    public MatchDto exploit(int matchId) {
        Match match = matchRepository.findById(matchId)
            .orElseThrow(() -> new ResourceNotFoundException("Match not found"));

        throw new UnsupportedOperationException("Use phase-specific methods (processSustain, submitSectorSelection, processScoreAndNextRound)");
    }


    private MatchDto toDto(Match match) {

        Map<String, Integer> score = new HashMap<>();
        for (var entry : match.getPlayers()) {
            score.put(entry.getUser().toString(), entry.getScore());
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
    private boolean checkIfPlayerInMatch(Match match, String requester){
        return match.getPlayers().stream().anyMatch(p -> p.getUser().getUsername().equals(requester));
    }
    private MatchState getState(Match match) {
        return MatchStateFactory.getState(match.getPhase());
    }
    @Transactional(readOnly = true)
    public int getCountOfPlayedMatches(int userId) {
        return matchRepository.countMatchByUserId(userId);
    }
}
