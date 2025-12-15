package es.us.dp1.lx_yy_25_26.my_game.services;

spring.main.allow-circular-references=true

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
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import es.us.dp1.lx_yy_25_26.my_game.user.UserService;





@Service
public class MatchService {
    private final MatchRepository matchRepository;
    private final BoardService boardService;
    private final GamePlayerRepository gamePlayerRepository;
    private final UserService userService;
    private final FriendService friendService;
    private final Map<CommandType, CommandExecution> commandStrategies;
    private static final int TRI_PRIME_LEVEL = 3;

    @Autowired
    public MatchService(MatchRepository matchRepository, BoardService boardService,
                        GamePlayerRepository gamePlayerRepository, UserService userService, List<CommandExecution> commandStrategies, FriendService friendService) {
        this.matchRepository = matchRepository;
        this.boardService = boardService;
        this.gamePlayerRepository = gamePlayerRepository;
        this.userService = userService;
        this.friendService = friendService;
        this.commandStrategies = commandStrategies.stream()
            .collect(Collectors.toMap(CommandExecution::getCommandType, commandStrategie -> commandStrategie));
    }

    @Autowired
    private BotService botService;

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
        if (match.getPassword() != null && !Objects.equals(match.getPassword(), password)) {
            throw new AccessDeniedException("Wrong Password");
        }
        match.addPlayer(user);
        matchRepository.save(match);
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
        Match m = getMatchById(id, username);
        User u = userService.findUser(username);
        m.removePlayer(u);
        matchRepository.save(m);
    }

    @Transactional
    public void removePlayer(String requestor, int matchId, User player) {
        Match m = getMatchById(matchId, requestor);
        User host = userService.findUser(requestor);
        if (m.getCreator().getUsername().equals(host.getUsername())) {
            exitGame(matchId, player.getUsername());
        } else {
            throw new AccessDeniedException("You are not the host of this match");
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
        assertIsInPhase(match,  GamePhase.LOBBY);
        if (match.getPlayers().size() != MAX_PLAYERS) {
            throw new IllegalStateException("Need exactly 3 players to start");
        }
        if (!match.getCreator().getUsername().equals(username)) {
            throw new AccessDeniedException("You are not the host of this match");
        }
        boardService.populateStandardLayout(match);
        match.setPhase(GamePhase.INITIAL_PLACING);
        match.setRound(1);
        match.setStart(LocalDateTime.now());
        handleBotIfNeeded(match);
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
        System.out.println("[PLAN] matchId=" + matchId + " playerId=" + playerId + " commands=" + commands);
        User u =  userService.findUser(playerId);
        Match match = getMatchById(matchId, u.getUsername());
        GamePlayer gamePlayer = match.getPlayers().stream().filter(p -> p.getUser().getId() == playerId).findAny()
            .orElseThrow(() -> new ResourceNotFoundException("Player not found"));
        if (gamePlayer.getPlan().size() == COMMAND_COUNT) {
            throw new IllegalStateException("Already submitted plans for this round");
        }
        assertIsInPhase(match, GamePhase.PLAN);
        if (commands.size() != COMMAND_COUNT || commands.stream().distinct().count() != COMMAND_COUNT) {
            throw new IllegalArgumentException("Each command can only be chosen once");
        }
        gamePlayer.setPlan(commands);
        gamePlayerRepository.save(gamePlayer);
        if (allPlansSubmitted(match)) {
            match.updatePlayerOrder();
            match.updatePhase();
            handleBotIfNeeded(match);
        }
        return toDto(match);
    }

    private boolean allPlansSubmitted (Match match){
        List<GamePlayer> gamePlayers = match.getPlayers();
        for (GamePlayer gamePlayer : gamePlayers) {
            if (gamePlayer.getPlan() == null || gamePlayer.getPlan().isEmpty()) {
                if (gamePlayer.getUser().getIsBot()) {
                    botService.handleBotTurn(match, gamePlayer);
                    return allPlansSubmitted(match);}
                return false;}
        }
        return true;
    }

    private void assertIsInPhase(Match match, GamePhase gamePhase) {
        if (match.getPhase() != gamePhase) {
            throw new IllegalStateException("Game not in " + gamePhase.toString() + " phase");
        }
    }

    @Transactional
    public MatchDto submitInitialPlacement(int matchId, PlacingDto m, String username) {
        Match match = getMatchById(matchId, username);
        User user = userService.findUser(username);
        assertIsInPhase(match, GamePhase.INITIAL_PLACING);
        User player = match.getCurrentPlayer().getUser();
        if (player.getUsername().equals(user.getUsername())) {
            boardService.placeInitalShips(match, m, user);
            return toDto(match.incrementInitialPerformIndex());
        }
        else throw new AccessDeniedException("It is not your turn");
    }


    @Transactional
    @SuppressWarnings("unchecked")
    public  <T> MatchDto executeStrategy(int matchId, T payload, String username, CommandType commandType) {
        Match match = getMatchById(matchId, username);
        User user = userService.findUser(username);
        GamePhase expectedPhase = getPhaseForCommand(commandType);
        assertIsInPhase(match, expectedPhase);
        CommandExecution<T> strategy = commandStrategies.get(commandType);
        if (strategy == null) {
            throw new UnsupportedOperationException("No strategy implemented for " + commandType);
        }
        boolean endOfTurn = strategy.execute(match, user, payload);
        if (endOfTurn) {
            match.updatePerformIndex();
            handleBotIfNeeded(match);
        }
        if (match.getPhase() == GamePhase.EXPLOIT_SUSTAIN) {
            return processSustain(matchId);
        }
        matchRepository.save(match);
        return toDto(match);
    }

    private GamePhase getPhaseForCommand(CommandType type) {
        return switch (type) {
            case EXPAND -> GamePhase.PERFORM_EXPAND;
            case EXPLORE -> GamePhase.PERFORM_EXPLORE;
            case EXTERMINATE -> GamePhase.PERFORM_EXTERMINATE;
        };
    }

    @Transactional
    public MatchDto skipPerformStep(int matchId, String username) {
        Match match = matchRepository.findById(matchId)
            .orElseThrow(() -> new ResourceNotFoundException("Match not found"));
        User user = userService.findUser(username);

        if (!match.isInPerformPhase()) {
            throw new IllegalStateException("Game is not in PERFORM phase");
        }
        if (!match.getCurrentPlayer().getUser().equals(user)) {
            throw new AccessDeniedException("It is not your turn to skip.");
        }

        match.updatePerformIndex();
        handleBotIfNeeded(match);

        if (match.getPhase() == GamePhase.EXPLOIT_SUSTAIN) {
            processSustain(matchId);
        }

        matchRepository.save(match);
        return toDto(match);
    }


    @Transactional
    public MatchDto processSustain(int matchId) {
        Match match = matchRepository.findById(matchId)
            .orElseThrow(() -> new ResourceNotFoundException("Match not found"));

        if (match.getPhase() != GamePhase.EXPLOIT_SUSTAIN) {
            throw new IllegalStateException("Game is not in EXPLOIT_SUSTAIN phase");
        }

        boolean gameEndsEarly = boardService.sustainShips(match);

        if (gameEndsEarly || match.getRound() >= Match.MAX_ROUND) {
            processFinalScoring(match);
        } else {
            match.setPhase(GamePhase.EXPLOIT_SELECT);
            match.setCurrentPerformIndex(match.getStartPlayerIndex());
            handleBotIfNeeded(match);
            matchRepository.save(match);
        }
        return toDto(match);
    }

    @Transactional
    public MatchDto submitSectorSelection(int matchId, SectorSelectionDto selectionDto, String username) {
        Match match = matchRepository.findById(matchId)
            .orElseThrow(() -> new ResourceNotFoundException("Match not found"));
        User user = userService.findUser(username);
        GamePlayer player = match.getGameplayer(user);

        if (match.getPhase() != GamePhase.EXPLOIT_SELECT) {
            throw new IllegalStateException("Game is not in EXPLOIT_SELECT phase");
        }

        if (!player.equals(match.getCurrentPlayer())) {
            throw new AccessDeniedException("It is not your turn to select a sector.");
        }

        GamePlayer triPrimeController = getTriPrimeController(match);
        boolean controlsTriPrime = player.equals(triPrimeController);

        int requiredSelections = 1;
        if (controlsTriPrime) {
            requiredSelections = 2;
        }

        if (selectionDto.chosenSectorIds().size() != requiredSelections) {
            throw new IllegalArgumentException("Invalid number of sectors selected. Required: " + requiredSelections);
        }

        List<Integer> existingScoredIds = match.getScoredSectorIds();
        Set<Integer> submittedIds = new HashSet<>();

        for (Integer sectorId : selectionDto.chosenSectorIds()) {
            BoardSector sector = match.getSectors().stream()
                .filter(s -> s.getId().equals(sectorId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Sector ID not found."));

            if (isTriPrimeSector(sector)) {
                throw new IllegalArgumentException("The central Tri-Prime sector cannot be selected for scoring during the Exploit phase.");
            }

            boolean isOccupied = sector.getHexes().stream()
                .anyMatch(h -> h.getOwner() != null);
            if (!isOccupied) {
                throw new IllegalArgumentException("Cannot select an unoccupied sector.");
            }

            if (existingScoredIds.contains(sectorId) || submittedIds.contains(sectorId)) {
                throw new IllegalArgumentException("Sector has already been scored this round.");
            }

            submittedIds.add(sectorId);
        }

        match.getScoredSectorIds().addAll(submittedIds);

        int playersCount = match.getPlayers().size();
        match.setCurrentPerformIndex((match.getCurrentPerformIndex() + 1) % playersCount);
        handleBotIfNeeded(match);

        int expectedMaxSelections = playersCount + (triPrimeController != null ? 1 : 0);

        if (match.getScoredSectorIds().size() >= expectedMaxSelections) {
            match.setPhase(GamePhase.EXPLOIT_SCORE);
            match.setCurrentPerformIndex(match.getStartPlayerIndex());
            handleBotIfNeeded(match);
        }

        matchRepository.save(match);
        return toDto(match);
    }

    @Transactional
    public MatchDto processScoreAndNextRound(int matchId, String username) {
        Match match = matchRepository.findById(matchId)
            .orElseThrow(() -> new ResourceNotFoundException("Match not found"));
        User user = userService.findUser(username);

        if (match.getPhase() != GamePhase.EXPLOIT_SCORE) {
            throw new IllegalStateException("Game is not in EXPLOIT_SCORE phase");
        }

        if (!user.equals(match.getStartPlayer().getUser())) {
            throw new AccessDeniedException("Only the Start Player can initiate scoring.");
        }

        for (Integer sectorId : match.getScoredSectorIds()) {
            BoardSector sector = match.getSectors().stream()
                .filter(s -> s.getId().equals(sectorId))
                .findFirst()
                .orElse(null);

            if (sector != null) {
                for (GamePlayer player : match.getPlayers()) {
                    int vp = boardService.scoreSector(sector, player, false);
                    player.setScore(player.getScore() + vp);
                    gamePlayerRepository.save(player);
                }
            }
        }

        if (match.getRound() >= Match.MAX_ROUND) {
            processFinalScoring(match);
        } else {
            match.setRound(match.getRound() + 1);
            match.setCardIndex(0);

            int nextStartPlayerIndex = (match.getStartPlayerIndex() + 1) % match.getPlayers().size();
            match.setStartPlayerIndex(nextStartPlayerIndex);

            match.getScoredSectorIds().clear();
            match.getPlayers().forEach(p -> {
                p.setPlan(Collections.emptyList());
                p.setExploreMovesCommited(0);
            });

            match.setPhase(GamePhase.PLAN);
            match.setCurrentPerformIndex(match.getStartPlayerIndex());
            handleBotIfNeeded(match);
        }

        matchRepository.save(match);
        return toDto(match);
    }

    private void processFinalScoring(Match match) {
        if (match.getPhase() == GamePhase.FINISHED) return;

        for (BoardSector sector : match.getSectors()) {
            for (GamePlayer player : match.getPlayers()) {
                int vp = boardService.scoreSector(sector, player, true);
                player.setScore(player.getScore() + vp);
                gamePlayerRepository.save(player);
            }
        }

        match.setPhase(GamePhase.FINISHED);
        match.setFinish(LocalDateTime.now());
        matchRepository.save(match);
    }

    private GamePlayer getTriPrimeController(Match match) {
        return match.getSectors().stream()
            .flatMap(sector -> sector.getHexes().stream())
            .filter(hex -> hex.getLevel() == TRI_PRIME_LEVEL)
            .map(h -> {
                if (h.getOwner() == null || h.getShips() == 0) return null;
                return h.getOwner();
            })
            .filter(Objects::nonNull)
            .findFirst()
            .orElse(null);
    }

    private boolean isTriPrimeSector(BoardSector sector) {
        return sector.getHexes().stream().anyMatch(hex -> hex.getLevel() == TRI_PRIME_LEVEL);
    }

    private boolean playerControlsTriPrime(Match match, GamePlayer player) {
        GamePlayer controller = getTriPrimeController(match);
        return controller != null && controller.equals(player);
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

    @Transactional(readOnly = true)
    public List<SectorSelectionDto> getLegalExploitSelections(Match match, GamePlayer player) {

        if (match.getPhase() != GamePhase.EXPLOIT_SELECT) {
            return List.of();
        }

        if (!player.equals(match.getCurrentPlayer())) {
            return List.of();
        }

        boolean controlsTriPrime = playerControlsTriPrime(match, player);
        int requiredSelections = controlsTriPrime ? 2 : 1;

        Set<Integer> alreadyScored = new HashSet<>(match.getScoredSectorIds());

        // Step 1: collect all selectable sectors
        List<Integer> selectableSectorIds = match.getSectors().stream()
            .filter(sector -> !isTriPrimeSector(sector))
            .filter(sector ->
                sector.getHexes().stream().anyMatch(h -> h.getOwner() != null)
            )
            .map(BoardSector::getId)
            .filter(id -> !alreadyScored.contains(id))
            .toList();

        // Step 2: generate combinations
        List<SectorSelectionDto> results = new ArrayList<>();

        if (requiredSelections == 1) {
            for (Integer id : selectableSectorIds) {
                results.add(new SectorSelectionDto(List.of(id)));
            }
        } else {
            // combinations of size 2
            for (int i = 0; i < selectableSectorIds.size(); i++) {
                for (int j = i + 1; j < selectableSectorIds.size(); j++) {
                    results.add(
                        new SectorSelectionDto(
                            List.of(selectableSectorIds.get(i), selectableSectorIds.get(j))
                        )
                    );
                }
            }
        }

        return results;
    }

    private void handleBotIfNeeded(Match match) {
        GamePlayer current = match.getCurrentPlayer();

        if (current != null && current.getUser().getIsBot()) {
            botService.handleBotTurn(match, current);
        }
    }

}
