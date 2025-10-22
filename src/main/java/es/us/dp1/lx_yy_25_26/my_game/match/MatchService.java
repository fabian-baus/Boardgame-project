package es.us.dp1.lx_yy_25_26.my_game.match;


import es.us.dp1.lx_yy_25_26.my_game.exceptions.AccessDeniedException;
import es.us.dp1.lx_yy_25_26.my_game.exceptions.MatchFullException;
import es.us.dp1.lx_yy_25_26.my_game.exceptions.ResourceNotFoundException;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import es.us.dp1.lx_yy_25_26.my_game.user.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

@Service
public class MatchService {
    MatchRepository matchRepository;
    UserRepository userRepository;

    @Autowired
    public MatchService(MatchRepository matchRepository, UserRepository userRepository) {
        this.matchRepository = matchRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly=true)
    public List<Match> getAllMatches(){
        return matchRepository.findAll();
    }

    @Transactional(readOnly=true)
    public List<Match> getMatchesByName(String namepatterm){
        return matchRepository.findAll();
    }

    @Transactional
    public Match save(Match m) {
        matchRepository.save(m);
        return m;
    }
    @Transactional
    public void joinMatch (String username, int matchId, String password) {
        Optional<Match> m = matchRepository.findById(matchId);
        Optional<User> u = userRepository.findByUsername(username);
        //System.out.println("yooy" + password.getPassword());
        //System.out.println(u.get().getId());
        if (m.isPresent() && u.isPresent()) {
            System.out.println("sus");
            Match m2 = m.get();
            User u2 = u.get();
            if (!(m2.getPlayers().size() < 3)){
                throw new MatchFullException("Too many people");
            }
            if (m2.getPassword() != null) {
                if (!Objects.equals(m2.getPassword(), password)) {
                    throw new AccessDeniedException("Wrong Password");
                }
            }
            Set<User> players = m2.getPlayers();
            players.add(u2);
            m2.setPlayers(players);
            matchRepository.save(m2);
        } else {
            throw new ResourceNotFoundException("Match or User not found");
        }
    }
    @Transactional
    public void exitGame(int id, String username){
        Optional<Match> m = matchRepository.findById(id);
        Optional<User> u = userRepository.findByUsername(username);
        if (m.isPresent() && u.isPresent()) {
            Set<User> players = m.get().getPlayers();
            players.remove(u.get());
            m.get().setPlayers(players);
            matchRepository.save(m.get());
        }
    }
    @Transactional(readOnly=true)
    public Optional<Match> getMatchById(Integer id) {
        return matchRepository.findById(id);
    }

    @Transactional
    public void delete(Integer id) {
        matchRepository.deleteById(id);
    }

    @Transactional
    public Match createMatch(User creator, Match match) {
        match.setCreator(creator);
        match.getPlayers().add(creator);
        return matchRepository.save(match);
    }

}
