package es.us.dp1.lx_yy_25_26.my_game.entities;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import es.us.dp1.lx_yy_25_26.my_game.exceptions.MatchFullException;
import es.us.dp1.lx_yy_25_26.my_game.exceptions.ResourceNotFoundException;
import es.us.dp1.lx_yy_25_26.my_game.model.NamedEntity;
import es.us.dp1.lx_yy_25_26.my_game.model.game.Colour;
import es.us.dp1.lx_yy_25_26.my_game.model.game.CommandType;
import es.us.dp1.lx_yy_25_26.my_game.model.game.GamePhase;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;
import org.jpatterns.gof.StatePattern;
import org.jpatterns.jee.ModelViewController;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Getter
@Setter
@Entity
@StatePattern.Context
@ModelViewController.Model
public class Match extends NamedEntity {
    public static final int COMMAND_COUNT = 3;
    public static final int MAX_PLAYERS = 3;
    public static final int MAX_PERFORM_INDEX = 2;
    public static final int MAX_ROUND = 9;
    public static final int MAX_INITIAL_ROUNDS = 2;
    public static final int MAX_FLEET_MOVEMENTS = 3;
    private static final int TRI_PRIME_LEVEL = 3;
    public static final int MAX_CARD_INDEX = 2;

    LocalDateTime start;
    LocalDateTime finish;
    String password;
    @ManyToOne
    @JoinColumn(name = "creator_id")
    User creator;

    @OneToMany(mappedBy = "match", cascade = CascadeType.ALL, orphanRemoval = true)
    List<GamePlayer> players = new ArrayList<>();

    @ManyToMany
    @JoinTable(
        name = "match_viewers",
        joinColumns = @JoinColumn(name = "match_id"),
        inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private List<User> viewers = new ArrayList<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "match_scored_sectors", joinColumns = @JoinColumn(name = "match_id"))
    @Column(name = "sector_id")
    private List<Integer> scoredSectorIds = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    private GamePhase phase;
    private int round;
    private int placementRound;
    private int startPlayerIndex;
    private int currentPerformIndex;
    private int cardIndex = 0;

    // @OneToMany(mappedBy = "match", cascade = CascadeType.ALL)
    // @OrderBy("boardIndex ASC")
    // private List<BoardSector> sectors = new ArrayList<>();

    @OneToOne(mappedBy = "match", cascade = CascadeType.ALL, orphanRemoval = true)
    private Board board;

    public boolean equals (Match m1){
        if (m1 == null) return false;
        return (m1.getId().equals(this.getId()));
    }

    public void addViewer(User user){
        if (this.viewers.stream().anyMatch(u -> u.equals(user))) {
            throw new IllegalStateException("Viewer already added");
        }
        this.viewers.add(user);
    }
    public boolean checkIfUserIsViewer(User user){
        return this.viewers.stream().anyMatch(u -> u.equals(user));
    }

    public void addPlayer(User user) {
        if (this.phase != GamePhase.LOBBY) {
            throw new IllegalStateException("Match is not in LOBBY phase.");
        }
        if (this.players.size() >= 3) {
            throw new MatchFullException("Game already full");
        }
        if (this.players.stream().anyMatch(gp -> gp.getUser().equals(user))) {
            throw new IllegalStateException("Player already added");
        }
        GamePlayer gamePlayer = new GamePlayer();
        gamePlayer.setUser(user);
        gamePlayer.setName(user.getUsername());
        gamePlayer.setPerformIndex(players.size());
        gamePlayer.setMatch(this);
        gamePlayer.setScore(0);
        gamePlayer.setColour(Colour.values()[players.size()]);
        this.players.add(gamePlayer);
    }

    public void removePlayer(User user) {
        if (this.phase != GamePhase.LOBBY) {
            throw new IllegalStateException("Match is not in LOBBY phase.");
        }
        if (this.players.stream().noneMatch(gp -> gp.getUser().equals(user))) {
            throw new IllegalStateException("Player not in match");
        }
        this.players.removeIf(gp -> gp.getUser().equals(user));
    }
    public boolean isHost(User user){
        return creator.getUsername().equals(user.getUsername());
    }
    public boolean isPasswordCorrect(String passwordToCheck) {
        if (this.password == null) return true;
        return this.password.equals(passwordToCheck);
    }
    public GamePlayer getGameplayer(User user){
        for (GamePlayer gp : this.players) {
            if (gp.getUser().equals(user)) {
                return gp;
            }
        }
        return null;
    }
    public boolean isInPerformPhase(){
        return (phase.equals(GamePhase.PERFORM_EXPAND) || phase.equals(GamePhase.PERFORM_EXPLORE) || phase.equals(GamePhase.PERFORM_EXTERMINATE));
    }

    private GamePlayer calculateNextPlayer(List<GamePlayer> players, int cardIndex) {
        if (cardIndex > MAX_CARD_INDEX) {
            throw new IllegalStateException("Card index out of bounds");
        }
        List<CommandType> priority = List.of(CommandType.EXPAND, CommandType.EXPLORE, CommandType.EXTERMINATE);

        for (CommandType command : priority) {
            Optional<GamePlayer> found = players.stream()
                .filter(p -> p.getPlan().get(cardIndex).equals(command))
                .findFirst();
            if (found.isPresent()) return found.get();
        }
        throw new IllegalStateException("Card Selection not valid");
    }

    private int getPlayerIndex(GamePlayer gamePlayer) {
        for (int i = 0; i < players.size(); i++) {
            if (gamePlayer.getId().equals(players.get(i).getId())) {
                return i;
            }
        }
        return -1;
    }

    public void updatePlayerOrder(){
        GamePlayer first = calculateNextPlayer(new ArrayList<>(players), cardIndex);
        GamePlayer second = calculateNextPlayer(
            new ArrayList<>(players).stream().filter(p -> !p.getId().equals(first.getId())).toList(),
            cardIndex
        );
        GamePlayer third = calculateNextPlayer(
            new ArrayList<>(players).stream().filter(p -> !p.getId().equals(first.getId()) && !p.getId().equals(second.getId())).toList(),
            cardIndex
        );
        players.get(getPlayerIndex(first)).setPerformIndex(0);
        players.get(getPlayerIndex(second)).setPerformIndex(1);
        players.get(getPlayerIndex(third)).setPerformIndex(2);
    }

    public void updatePhase(){
        GamePlayer currentPlayer = getCurrentPlayer();
        switch (currentPlayer.getPlan().get(cardIndex)){
            case EXPAND -> setPhase(GamePhase.PERFORM_EXPAND);
            case EXPLORE -> setPhase(GamePhase.PERFORM_EXPLORE);
            case EXTERMINATE ->  setPhase(GamePhase.PERFORM_EXTERMINATE);
            default -> throw new IllegalStateException("Invalid phase");
        }
    }
    public GamePlayer getCurrentPlayer(){
        return players.stream().filter(p -> p.getPerformIndex() == currentPerformIndex).findFirst().orElseThrow(IllegalStateException::new);
    }

    public void updatePerformIndex() {
        if (cardIndex >= COMMAND_COUNT - 1 && currentPerformIndex == MAX_PERFORM_INDEX) {
            currentPerformIndex = 0;
            cardIndex = 0;
            setPhase(GamePhase.EXPLOIT_SUSTAIN);
            return;
        }

        if (round > MAX_ROUND || currentPerformIndex > MAX_PERFORM_INDEX) {
            throw new IllegalStateException("Illegal round or perform index");
        }
        if (currentPerformIndex == MAX_PERFORM_INDEX){
            cardIndex++;
            currentPerformIndex = 0;
            updatePlayerOrder();
        } else {
            getCurrentPlayer().resetMovesCommited();
            currentPerformIndex++;
        }
        updatePhase();
    }

    public GamePlayer getStartPlayer(){
        return players.stream().filter(p -> p.getPerformIndex() == startPlayerIndex).findFirst().orElseThrow(IllegalStateException::new);
    }

    public int getCommandSize(CommandType commandType){
        return (4 - ((int) this.getPlayers().stream().map(x -> x.getPlan().get(this.cardIndex)).filter(x -> x.equals(commandType)).count()));
    }

    public Match incrementInitialPerformIndex() {
        if (this.placementRound >= MAX_INITIAL_ROUNDS || this.currentPerformIndex > MAX_PERFORM_INDEX || this.phase != GamePhase.INITIAL_PLACING) {
            throw new IllegalStateException("An error occured");
        }
        if ((this.placementRound == 1 && this.currentPerformIndex == 0)){ // means placement is complete
            this.phase = GamePhase.PLAN;
        } else if (this.placementRound == 0 && this.currentPerformIndex == MAX_PERFORM_INDEX) {
            this.placementRound = 1;
        } else {
            if (this.placementRound == 1) {
                this.currentPerformIndex -= 1;
            } else {
                this.currentPerformIndex += 1;
            }
        }
        return this;
    }

    public void startNewRound(){
        if (round >= MAX_ROUND){
            throw new IllegalStateException("Illegal round index");
        }
        this.round++;
        cardIndex = 0;

        this.startPlayerIndex = (this.startPlayerIndex + 1) % this.players.size();

        this.scoredSectorIds.clear();
        this.phase = GamePhase.PLAN;
        this.currentPerformIndex = this.startPlayerIndex;

        for (GamePlayer p : this.players) {
            p.setPlan(new ArrayList<>());
            p.setMovesCommited(0);
        }
    }
    public boolean isCurrentCommand(CommandType command){
        return (command).equals(getCurrentPlayer().getPlan().get(this.cardIndex));
    }

    public boolean allPlansSubmitted (){
        List<GamePlayer> gamePlayers = this.getPlayers();
        for (GamePlayer gamePlayer : gamePlayers) {
            if (gamePlayer.getPlan() == null || gamePlayer.getPlan().isEmpty()) {return false;}
        }
        return true;
    }

    public boolean isTriPrimeSector(BoardSector sector) {
        return sector.getHexes().stream().anyMatch(hex -> hex.getLevel() == TRI_PRIME_LEVEL);
    }

    public GamePlayer getTriPrimeController() {
        return this.getSectors().stream()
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
    public boolean checkIfPlayerInMatch(String requester){
        return this.players.stream().anyMatch(p -> p.getUser().getUsername().equals(requester));
    }
}
