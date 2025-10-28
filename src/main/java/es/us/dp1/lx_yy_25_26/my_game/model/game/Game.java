package es.us.dp1.lx_yy_25_26.my_game.model.game;

import es.us.dp1.lx_yy_25_26.my_game.model.board.Board;
import es.us.dp1.lx_yy_25_26.my_game.model.player.PlayerId;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public final class Game {

    private static final AtomicInteger COUNTER = new AtomicInteger(0);
    private final int gameNumber = COUNTER.incrementAndGet();

    private final Board board;
    private final Rules rules;
    private final long seed;

    // STATE
    private final List<PlayerId> playerIds = new ArrayList<>(3);
    private final Map<PlayerId, Integer> score = new HashMap<>();
    private final Map<PlayerId, List<CommandType>> plans = new HashMap<>();

    private GamePhase phase = GamePhase.LOBBY;
    private int round = 0;
    private int startPlayerIndex = 0;
    private int currentPerformIndex = 0;

    public GamePhase getPhase() { return phase; }
    public int getRound() { return round; }
    public int getGameNumber() { return gameNumber; }
    public int getStartPlayerIndex() { return startPlayerIndex; }
    public List<PlayerId> getPlayerIds() { return Collections.unmodifiableList(playerIds); }

    public Game(Board board, Rules rules, long seed) {
        this.board = Objects.requireNonNull(board);
        this.rules = Objects.requireNonNull(rules);
        this.seed  = seed;
    }

    // LOBBY
    public void addPlayer(PlayerId player) {
        ensurePhase(GamePhase.LOBBY);
        if (playerIds.contains(player))
            throw new IllegalStateException("Player already added");
        if (playerIds.size() >= 3)
            throw new IllegalStateException("Game already full (3 players)");
        playerIds.add(player);
        score.put(player, 0);
    }

    public void startGame() {
        ensurePhase(GamePhase.LOBBY);
        if (playerIds.size() != 3)
            throw new IllegalStateException("Need exactly 3 players to start");
        round = 1;
        startPlayerIndex = 0;
        board.initializeBoard(seed);
        board.placeStartingPositions(playerIds);
        phase = GamePhase.PLAN;
        System.out.println("Game #" + gameNumber + " started (Round " + round + ")");
    }

    public void setStartPlayer(PlayerId startPlayer) {
        ensurePhase(GamePhase.LOBBY);
        startPlayerIndex = playerIds.indexOf(startPlayer);
    }

    //Phase 1: Plan
    public void submitPlan(PlayerId player, List<CommandType> order) {
        ensurePhase(GamePhase.PLAN);
        ensurePlayerIsInGame(player);
        if (order == null || order.size() != 3)
            throw new IllegalArgumentException("A plan must contain exactly 3 commands");

        plans.put(player, List.copyOf(order));

        if (plans.size() == playerIds.size()) {
            revealPlans();
        }
    }

    private void revealPlans() {
        ensurePhase(GamePhase.PLAN);
        currentPerformIndex = 0;
        phase = GamePhase.PERFORM;
    }

    //Phase 2: Perform
    public void executePerformStep() {
        ensurePhase(GamePhase.PERFORM);
        if (currentPerformIndex >= 3) throw new IllegalStateException("All 3 steps already executed");

        Map<PlayerId, CommandType> stepCmd = new LinkedHashMap<>();
        for (PlayerId p : playerIds) {
            stepCmd.put(p, commandOf(p, currentPerformIndex));
        }
        // There is an ordner in which the cards have to placed
        CommandType[] order = { CommandType.EXPAND, CommandType.EXPLORE, CommandType.EXTERMINATE };

        for (CommandType cmd : order) {
            for (int i = 0; i < 3; i++) {  // da immer 3 Spieler
                PlayerId player = playerIds.get((startPlayerIndex + i) % 3);
                if (stepCmd.get(player) == cmd) {
                    //TODO
                }
            }
        }

        currentPerformIndex++;
        if (currentPerformIndex == 3) phase = GamePhase.EXPLOIT_SUSTAIN;
    }

    //Phase 3: Exploit
    public void executeExploitPhase() {
        ensurePhase(GamePhase.EXPLOIT_SUSTAIN);
        // TODO

        endRoundOrFinish();
    }

    // ROUND HANDLING
    private void endRoundOrFinish() {
        round++;
        if (round > 9) {
            phase = GamePhase.FINISHED;
            return;
        }

        plans.clear();
        currentPerformIndex = 0;

        phase = GamePhase.PLAN;
    }

    //HELPERS
    private CommandType commandOf(PlayerId p, int step) {
        List<CommandType> order = plans.get(p);
        return order.get(step);
    }

    private void ensurePhase(GamePhase expected) {
        if (phase != expected)
            throw new IllegalStateException("Expected " + expected + " but was " + phase);
    }

    private void ensurePlayerIsInGame(PlayerId p) {
        if (!playerIds.contains(p))
            throw new IllegalArgumentException("Unknown player " + p);
    }



    @Override
    public String toString() {
        return "Game #" + gameNumber + " [phase=" + phase + ", round=" + round + "]";
    }

    public Map<PlayerId, Integer> getScore() {
        return Collections.unmodifiableMap(score);
    }
}
