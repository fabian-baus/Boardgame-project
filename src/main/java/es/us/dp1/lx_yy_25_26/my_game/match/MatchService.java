package es.us.dp1.lx_yy_25_26.my_game.match;

import es.us.dp1.lx_yy_25_26.my_game.api.dto.MatchDto;
import es.us.dp1.lx_yy_25_26.my_game.exceptions.AccessDeniedException;
import es.us.dp1.lx_yy_25_26.my_game.exceptions.MatchFullException;
import es.us.dp1.lx_yy_25_26.my_game.exceptions.ResourceNotFoundException;
import es.us.dp1.lx_yy_25_26.my_game.model.game.CommandType;
import es.us.dp1.lx_yy_25_26.my_game.model.game.Game;
import es.us.dp1.lx_yy_25_26.my_game.model.game.GamePhase;
import es.us.dp1.lx_yy_25_26.my_game.model.player.PlayerId;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import es.us.dp1.lx_yy_25_26.my_game.user.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class MatchService {

    private final MatchRepository matchRepository;
    private final UserRepository userRepository;

    @Autowired
    public MatchService(MatchRepository matchRepository, UserRepository userRepository) {
        this.matchRepository = matchRepository;
        this.userRepository = userRepository;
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
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (match.getPlayers().size() >= 3) throw new MatchFullException("Too many people");
        if (match.getPassword() != null && !Objects.equals(match.getPassword(), password)) {
            throw new AccessDeniedException("Wrong Password");
        }

        Set<User> players = new HashSet<>(match.getPlayers());
        players.add(user);
        match.setPlayers(players);
        matchRepository.save(match);
    }

    @Transactional
    public void exitGame(int id, String username) {
        Optional<Match> m = matchRepository.findById(id);
        Optional<User> u = userRepository.findByUsername(username);
        if (m.isPresent() && u.isPresent()) {
            Set<User> players = m.get().getPlayers();
            players.remove(u.get());
            m.get().setPlayers(players);
            matchRepository.save(m.get());
        }
    }

    @Transactional(readOnly = true)
    public Optional<Match> getMatchById(Integer id) {
        return matchRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<Match> getMatchByStatus(String status) {
        List<Match> matches = matchRepository.findAll();
        if (status != null) {
            switch (status) {
                case "finished" -> {
                    return matches.stream().filter(match -> match.finish != null).toList();
                }
                case "waiting" -> {
                    return matches.stream().filter(match -> match.start == null).toList();
                }
                case "playing" -> {
                    return matches.stream().filter(match -> match.start != null && match.finish == null).toList();
                }
            }
        }
        return matches;
    }

    @Transactional
    public void delete(Integer id) {
        matchRepository.deleteById(id);
    }

    @Transactional
    public Match createMatch(String creator, String name, String password) {
        User creatorUser = userRepository.findByUsername(creator)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Match match = new Match();
        match.setName(name);
        match.setPassword(password);
        match.setCreator(creatorUser);

        Set<User> players = new HashSet<>(match.getPlayers());
        players.add(creatorUser);
        match.setPlayers(players);

        return matchRepository.save(match);
    }

    @Transactional(readOnly = true)
    public MatchDto get(int matchId) {
        Match match = matchRepository.findById(matchId)
            .orElseThrow(() -> new ResourceNotFoundException("Match not found"));
        return toDto(match);
    }

    @Transactional
    public MatchDto submitPlan(int matchId, String playerId, List<CommandType> commands) {
        System.out.println("[PLAN] matchId=" + matchId + " playerId=" + playerId + " commands=" + commands);
        Match match = matchRepository.findById(matchId)
            .orElseThrow(() -> new ResourceNotFoundException("Match not found"));
        Game game = match.getGame();
        PlayerId pid = new PlayerId(playerId);
        game.submitPlan(pid, commands);
        return toDto(match);
    }

    @Transactional
    public MatchDto performStep(int matchId) {
        Match match = matchRepository.findById(matchId)
            .orElseThrow(() -> new ResourceNotFoundException("Match not found"));
        Game game = match.getGame();
        if (game.getPhase() != GamePhase.PERFORM) throw new IllegalStateException("Game is not in PERFORM phase");
        game.executePerformStep();
        return toDto(match);
    }

    @Transactional
    public MatchDto exploit(int matchId) {
        Match match = matchRepository.findById(matchId)
            .orElseThrow(() -> new ResourceNotFoundException("Match not found"));
        Game game = match.getGame();
        if (game.getPhase() != GamePhase.EXPLOIT_SUSTAIN)
            throw new IllegalStateException("Game is not in EXPLOIT_SUSTAIN phase");
        game.executeExploitPhase();
        return toDto(match);
    }


    private MatchDto toDto(Match match) {
        Game game = match.getGame();

        Map<String, Integer> score = new HashMap<>();
        for (var entry : game.getScore().entrySet()) {
            score.put(entry.getKey().toString(), entry.getValue());
        }

        List<String> players = new ArrayList<>();
        for (var pid : game.getPlayerIds()) {
            players.add(pid.toString());
        }

        return new MatchDto(
            match.getId(),
            game.getPhase(),
            game.getRound(),
            game.getStartPlayerIndex(),
            game.getGameNumber(),
            players,
            score
        );
    }
}
