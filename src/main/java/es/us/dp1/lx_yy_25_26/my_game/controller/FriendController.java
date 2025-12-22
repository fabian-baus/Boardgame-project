package es.us.dp1.lx_yy_25_26.my_game.controller;

import org.jpatterns.jee.ModelViewController;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import es.us.dp1.lx_yy_25_26.my_game.api.dto.FriendRequestDto;
import es.us.dp1.lx_yy_25_26.my_game.services.FriendService;
import lombok.RequiredArgsConstructor;



@CrossOrigin(
    origins = "http://localhost:3000",
    methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE, RequestMethod.OPTIONS}
)
@RestController
@RequestMapping("/api/v1/friends")
@RequiredArgsConstructor
@ModelViewController.Controller
public class FriendController {
    private final FriendService friendService;

    @PostMapping("/request")
    public ResponseEntity<?> sendFriendRequest(@RequestBody FriendRequestDto request) {
        try {
            friendService.sendFriendRequest(request.getSenderId(), request.getReceiverId());
            return ResponseEntity.ok("Friend request sent.");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/accept")
    public ResponseEntity<?> acceptFriendRequest(@RequestParam Long requestId) {
        try {
            friendService.acceptFriendRequest(requestId);
            return ResponseEntity.ok("Friend request accepted.");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/decline")
    public ResponseEntity<?> declineFriendRequest(@RequestParam Long requestId) {
        try {
            friendService.declineFriendRequest(requestId);
            return ResponseEntity.ok("Friend request declined.");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/list")
    public ResponseEntity<?> getFriendsList(@RequestParam Integer userId) {
        try {
            return ResponseEntity.ok(friendService.getFriendsList(userId));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/pending")
    public ResponseEntity<?> getPendingRequests(@RequestParam Integer userId) {
        try {
            return ResponseEntity.ok(friendService.getPendingRequests(userId));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/remove")
    public ResponseEntity<?> removeFriend(@RequestParam Integer userId, @RequestParam Integer friendId) {
        try {
            friendService.removeFriend(userId, friendId);
            return ResponseEntity.ok("Friend removed.");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
