package es.us.dp1.lx_yy_25_26.my_game.entities;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.jpatterns.jee.ModelViewController;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ModelViewController.Model
public class FriendshipId {
    private Long user;
    private Long friend;
}
