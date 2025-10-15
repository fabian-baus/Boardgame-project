package es.us.dp1.lx_yy_25_26.my_game.match;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class MatchService {
    MatchRepository matchRepository;

    @Autowired
    public MatchService(MatchRepository matchRepository) {
        this.matchRepository = matchRepository;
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

    @Transactional(readOnly=true)
    public Optional<Match> getMatchById(Integer id) {
        return matchRepository.findById(id);
    }

    @Transactional
    public void delete(Integer id) {
        matchRepository.deleteById(id);
    }
}
