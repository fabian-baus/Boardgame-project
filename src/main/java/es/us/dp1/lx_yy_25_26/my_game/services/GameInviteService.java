package es.us.dp1.lx_yy_25_26.my_game.services;

import es.us.dp1.lx_yy_25_26.my_game.entities.GameInvite;
import es.us.dp1.lx_yy_25_26.my_game.entities.Match;
import es.us.dp1.lx_yy_25_26.my_game.exceptions.ResourceNotFoundException;
import es.us.dp1.lx_yy_25_26.my_game.model.game.GamePhase;
import es.us.dp1.lx_yy_25_26.my_game.repositories.GameInviteRepository;
import es.us.dp1.lx_yy_25_26.my_game.repositories.MatchRepository;
import es.us.dp1.lx_yy_25_26.my_game.user.User;
import es.us.dp1.lx_yy_25_26.my_game.user.UserRepository;
import es.us.dp1.lx_yy_25_26.my_game.user.UserService;
import lombok.RequiredArgsConstructor;
import org.jpatterns.jee.ModelViewController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.logging.LoggingSystemFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@ModelViewController.Model
public class GameInviteService {
    private final GameInviteRepository gameInviteRepository;
    private final UserService userService;
    private final FriendService friendService;
    private final MatchService matchService;
    private static final Logger log = LoggerFactory.getLogger(GameInviteService.class);
    ;
    @Transactional
    public GameInvite sendInvite(String senderUsername, String recipientUsername, Integer matchId, String password) {
        User sender = userService.findUser(senderUsername);
        User recipient = userService.findUser(recipientUsername);
        Match match = matchService.getMatchAsPlayerById(matchId, senderUsername);

        if (sender.getId().equals(recipient.getId())) {
            throw new IllegalArgumentException("Cannot invite yourself");
        }

        if (!friendService.areFriends(senderUsername, recipientUsername)) {
            throw new IllegalArgumentException("Can only invite friends");
        }

        if (match.getPhase() != GamePhase.LOBBY) {
            throw new IllegalArgumentException("Match is not in LOBBY phase");
        }

        if (gameInviteRepository.existsBySenderUsernameAndRecipientUsernameAndMatchIdAndStatus(
            senderUsername, recipientUsername, matchId, GameInvite.GameInviteStatus.PENDING)) {
            throw new IllegalArgumentException("Invite already sent");
        }

        GameInvite invite = new GameInvite();
        invite.setSender(sender);
        invite.setRecipient(recipient);
        invite.setMatch(match);
        invite.setStatus(GameInvite.GameInviteStatus.PENDING);
        invite.setPassword(password);

        log.info("Game invite from {} sent to {} for match {} created", senderUsername, recipientUsername, matchId);

        return gameInviteRepository.save(invite);
    }

    @Transactional(readOnly = true)
    public List<GameInvite> getMyInvites(String username) {
        return gameInviteRepository.findByRecipientUsernameOrderByCreatedAtDesc(username);
    }

    @Transactional
    public GameInvite acceptInvite(String recipientUsername, Long inviteId) {
        GameInvite invite = gameInviteRepository.findByIdAndRecipientUsername(inviteId, recipientUsername)
            .orElseThrow(() -> new ResourceNotFoundException("GameInvite", "id", inviteId));

        if (invite.getStatus() != GameInvite.GameInviteStatus.PENDING) {
            throw new IllegalArgumentException("Invite is not pending");
        }

        matchService.joinMatch(recipientUsername, invite.getMatch().getId(), invite.getPassword());

        invite.setStatus(GameInvite.GameInviteStatus.ACCEPTED);
        invite.setRespondedAt(LocalDateTime.now());
        log.info("Game invite {} accepted by {} and joined match {}", inviteId, recipientUsername, invite.getMatch().getName());
        return gameInviteRepository.save(invite);
    }

    @Transactional
    public GameInvite declineInvite(String recipientUsername, Long inviteId) {
        GameInvite invite = gameInviteRepository.findByIdAndRecipientUsername(inviteId, recipientUsername)
            .orElseThrow(() -> new ResourceNotFoundException("GameInvite", "id", inviteId));

        if (invite.getStatus() != GameInvite.GameInviteStatus.PENDING) {
            throw new IllegalArgumentException("Invite is not pending");
        }

        invite.setStatus(GameInvite.GameInviteStatus.DECLINED);
        invite.setRespondedAt(LocalDateTime.now());
        return gameInviteRepository.save(invite);
    }
}
