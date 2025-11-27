package es.us.dp1.lx_yy_25_26.my_game.services;

import es.us.dp1.lx_yy_25_26.my_game.api.dto.ExploreDto;
import es.us.dp1.lx_yy_25_26.my_game.api.dto.MatchDto;
import es.us.dp1.lx_yy_25_26.my_game.api.dto.PlacingDto;
import es.us.dp1.lx_yy_25_26.my_game.api.dto.ExterminateDto;
import es.us.dp1.lx_yy_25_26.my_game.api.dto.SectorSelectionDto;
import es.us.dp1.lx_yy_25_26.my_game.entities.BoardSector;
import es.us.dp1.lx_yy_25_26.my_game.entities.GamePlayer;
import es.us.dp1.lx_yy_25_26.my_game.exceptions.AccessDeniedException;
import es.us.dp1.lx_yy_25_26.my_game.exceptions.MatchFullException;
import es.us.dp1.lx_yy_25_26.my_game.exceptions.ResourceNotFoundException;
import es.us.dp1.lx_yy_25_26.my_game.entities.Match;
import es.us.dp1.lx_yy_25_26.my_game.model.game.CommandType;
import es.us.dp1.lx_yy_25_26.my_game.model.game.GamePhase;
import es.us.dp1.lx_yy_25_26.my_game.repositories.GamePlayerRepository;
import es.us.dp1.lx_yy_25_26.my_game.repositories.MatchRepository;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import es.us.dp1.lx_yy_25_26.my_game.user.UserService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static es.us.dp1.lx_yy_25_26.my_game.entities.Match.*;

@Service
public class MatchService {
    private final MatchRepository matchRepository;
    private final BoardService boardService;
    private final GamePlayerRepository gamePlayerRepository;
    private final UserService userService;

    private static final int TRI_PRIME_LEVEL = 3;

    @Autowired
    public MatchService(MatchRepository matchRepository, BoardService boardService,
                        GamePlayerRepository gamePlayerRepository, UserService userService) {
        this.matchRepository = matchRepository;
        this.boardService = boardService;
        this.gamePlayerRepository = gamePlayerRepository;
        this.userService = userService;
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
        Match match = matchRepository.findById(matchId)
            .orElseThrow(() -> new ResourceNotFoundException("Match not found"));
        User user = userService.findUser(username);
        if (match.getPassword() != null && !Objects.equals(match.getPassword(), password)) {
            throw new AccessDeniedException("Wrong Password");
        }
        match.addPlayer(user);
        matchRepository.save(match);
    }

    @Transactional
    public void exitGame(int id, String username) {
        Optional<Match> m = matchRepository.findById(id);
        User u = userService.findUser(username);
        if (m.isPresent()) {
            m.get().removePlayer(u);
            matchRepository.save(m.get());
        } else  throw new ResourceNotFoundException("Something went wrong");
    }

    @Transactional
    public void removePlayer(String requestor, int matchId, User player) {
        Match m = matchRepository.findById(matchId)
            .orElseThrow(() -> new ResourceNotFoundException("Match not found"));
        User host = userService.findUser(requestor);
        if (m.getCreator().getUsername().equals(host.getUsername())) {
            exitGame(matchId, player.getUsername());
        } else {
            throw new AccessDeniedException("You are not the host of this match");
        }
    }

    @Transactional(readOnly = true)
    public Optional<Match> getMatchById(Integer id, String requestor) {
        Optional<Match> m = matchRepository.findById(id);
        if (m.isPresent() &&  checkIfPlayerInMatch(m.get(), requestor)) {
            return m;
        } else if (m.isEmpty()) {
            return Optional.empty();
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
    public Match startMatch(int matchId) {
        Match match = matchRepository.findById(matchId)
            .orElseThrow(() -> new RuntimeException("Match not found"));
        if (match.getPhase() != GamePhase.LOBBY) {
            throw new IllegalStateException("Game already started");
        }
        if (match.getPlayers().size() != MAX_PLAYERS) {
            throw new IllegalStateException("Need exactly 3 players to start");
        }

        boardService.populateStandardLayout(match);
        match.setPhase(GamePhase.INITIAL_PLACING);
        match.setRound(1);
        match.setStart(LocalDateTime.now());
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
        Match match = matchRepository.findById(matchId)
            .orElseThrow(() -> new ResourceNotFoundException("Match not found"));
        GamePlayer gamePlayer = match.getPlayers().stream().filter(p -> p.getUser().getId() == playerId).findAny()
            .orElseThrow(() -> new ResourceNotFoundException("Player not found"));
        if (gamePlayer.getPlan().size() == COMMAND_COUNT) {
            throw new IllegalStateException("Already submitted plans for this round");
        }
        gamePlayer.setPlan(commands);
        gamePlayerRepository.save(gamePlayer);
        if (allPlansSubmitted(matchId)) {
            match.updatePlayerOrder();
            match.updatePhase();
        }
        return toDto(match);
    }

    private boolean allPlansSubmitted (int matchId){
        Match match = matchRepository.findById(matchId)
            .orElseThrow(() -> new ResourceNotFoundException("Match not found"));
        List<GamePlayer> gamePlayers = match.getPlayers();
        for (GamePlayer gamePlayer : gamePlayers) {
            if (gamePlayer.getPlan() == null || gamePlayer.getPlan().isEmpty()) {return false;}
        }
        return true;
    }

    @Transactional
    public MatchDto submitInitialPlacement(int matchId, PlacingDto m, String username) {
        Match match = matchRepository.findById(matchId)
            .orElseThrow(() -> new ResourceNotFoundException("Match not found"));
        User user = userService.findUser(username);
        if (match.getPhase() != GamePhase.INITIAL_PLACING) {
            throw new IllegalStateException("Game not in placement phase");
        }
        User player = match.getCurrentPlayer().getUser();
        if (player.getUsername().equals(user.getUsername())) {
            boardService.placeInitalShips(match, m, user);
            return toDto(incrementPerformIndex(match));
        }
        else throw new AccessDeniedException("It is not your turn");
    }

    private Match incrementPerformIndex(Match match) {
        if (match.getPlacementRound() >= MAX_INITIAL_ROUNDS || match.getCurrentPerformIndex() > MAX_PERFORM_INDEX) {
            throw new IllegalStateException("An error occured");
        }
        if ((match.getPlacementRound() == 1 && match.getCurrentPerformIndex() == 0)){
            match.setPhase(GamePhase.PLAN);
        } else if (match.getPlacementRound() == 0 && match.getCurrentPerformIndex() == MAX_PERFORM_INDEX) {
            match.setCurrentPerformIndex(MAX_PERFORM_INDEX);
            match.setPlacementRound(1);
        } else {
            if (match.getPlacementRound() == 1) {
                match.setCurrentPerformIndex(match.getCurrentPerformIndex() - 1);
            } else {
                match.setCurrentPerformIndex(match.getCurrentPerformIndex() + 1);
            }
        }
        return matchRepository.save(match);
    }
    @Transactional
    public MatchDto performStepExpand(int matchId, PlacingDto placing, String player) {
        Match match = matchRepository.findById(matchId)
            .orElseThrow(() -> new ResourceNotFoundException("Match not found"));
        User user = userService.findUser(player);
        if (!match.isInPerformPhase()) throw new IllegalStateException("Game is not in PERFORM phase");
        performExpand(match, placing, user);
        match.updatePerformIndex();

        if (match.getPhase() == GamePhase.EXPLOIT_SUSTAIN) {
            processSustain(matchId);
        }

        match = matchRepository.save(match);
        return toDto(match);
    }

    private void performExpand (Match match, PlacingDto placing, User user){
        GamePlayer player = match.getGameplayer(user);
        if (player.equals(match.getCurrentPlayer()) && (CommandType.EXPAND).equals(player.getPlan().get(match.getCardIndex()))){
            int expandSize = getCommandSize(match, CommandType.EXPAND);
            System.out.println(expandSize);
            System.out.println(placing.hexes().size());
            if (placing.hexes().size() != expandSize) throw new IllegalStateException("Invalid amount of selected Hexes size");
            boardService.placeExpandShips(placing, player);
        } else {
            throw new AccessDeniedException("Game is not in EXPAND phase");
        }
    }

    @Transactional
    public MatchDto performStepExplore(int matchId, ExploreDto exploreDto, String player){
        Match match = matchRepository.findById(matchId)
            .orElseThrow(() -> new ResourceNotFoundException("Match not found"));
        User user = userService.findUser(player);
        if (!match.isInPerformPhase()) throw new IllegalStateException("Game is not in PERFORM phase");
        performExplore(match, exploreDto, user);
        match = matchRepository.save(match);

        if (match.getPhase() == GamePhase.EXPLOIT_SUSTAIN) {
            processSustain(matchId);
        }

        return toDto(match);
    }
    private void performExplore(Match match, ExploreDto exploreDto, User user){
        GamePlayer player = match.getGameplayer(user);
        if (player.equals(match.getCurrentPlayer()) && (CommandType.EXPLORE).equals(player.getPlan().get(match.getCardIndex()))){
            int exploreCount = getCommandSize(match, CommandType.EXPLORE);
            if (player.getExploreMovesCommited() >= exploreCount){ throw new IllegalStateException("Invalid amount fleet movements"); }
            if (exploreDto.path().size() > MAX_FLEET_MOVEMENTS || exploreDto.pathStates().size() > MAX_FLEET_MOVEMENTS || exploreDto.pathStates().isEmpty() || exploreDto.path().isEmpty()) {throw new IllegalArgumentException("Fleet movement is invalid");}
            boardService.placeExploreShips(exploreDto, player);
            if (player.getExploreMovesCommited() >= (exploreCount - 1)){
                match.updatePerformIndex();
            }
            player.incrementExploreMovesCommited();
        } else {
            throw new AccessDeniedException("Game is not in EXPLORE Phase");
        }
    }

    @Transactional
    public MatchDto performStepExterminate(int matchId, ExterminateDto exterminateDto, String player) {
        Match match = matchRepository.findById(matchId)
            .orElseThrow(() -> new ResourceNotFoundException("Match not found"));

        User user = userService.findUser(player);

        if (!match.isInPerformPhase()) {
            throw new IllegalStateException("Game is not in PERFORM phase");
        }
        performExterminate(match, exterminateDto, user);
        match.updatePerformIndex();

        if (match.getPhase() == GamePhase.EXPLOIT_SUSTAIN) {
            processSustain(matchId);
        }

        match = matchRepository.save(match);
        return toDto(match);
    }

    private void performExterminate(Match match, ExterminateDto exterminateDto, User user) {
        GamePlayer player = match.getGameplayer(user);
        if (player == null) {
            throw new IllegalStateException("Player not in match");
        }

        boolean isCurrentPlayer = player.equals(match.getCurrentPlayer());
        boolean hasExterminateCard =
            CommandType.EXTERMINATE.equals(player.getPlan().get(match.getCardIndex()));

        if (!isCurrentPlayer || !hasExterminateCard) {
            throw new AccessDeniedException("Game is not in EXTERMINATE phase for this player");
        }

        int exterminateCount = getCommandSize(match, CommandType.EXTERMINATE);
        if (exterminateDto == null || exterminateDto.invasions() == null || exterminateDto.invasions().isEmpty()) {
            throw new IllegalArgumentException("No invasions provided");
        }
        if (exterminateDto.invasions().size() > exterminateCount) {
            throw new IllegalStateException("Too many invasions for this command");
        }

        boardService.resolveExterminateInvasions(match, player, exterminateDto);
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

        int expectedMaxSelections = playersCount + (triPrimeController != null ? 1 : 0);

        if (match.getScoredSectorIds().size() >= expectedMaxSelections) {
            match.setPhase(GamePhase.EXPLOIT_SCORE);
            match.setCurrentPerformIndex(match.getStartPlayerIndex());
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
    private int getCommandSize(Match match, CommandType commandType){
        int r = (4 - ((int) match.getPlayers().stream().map(x -> x.getPlan().get(match.getCardIndex())).filter(x -> x.equals(commandType)).count()));
        System.out.println("koko" + r);
        return r;
    }
}
