package es.us.dp1.lx_yy_25_26.my_game.user;

import java.time.LocalDate;

import es.us.dp1.lx_yy_25_26.my_game.model.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "appusers")
@EqualsAndHashCode(of = "id")
public class User extends BaseEntity {

	@Column(unique = true)
	String username;
    String emailAdress;
    int age;
    LocalDate joinDate;
	String password;
    String nationality;

	@Column(name = "is_bot")
	Boolean isBot;

	@NotNull
	@ManyToOne(optional = false)
	@JoinColumn(name = "authority")
	Authorities authority;

	public Boolean hasAuthority(String auth) {
		return authority.getAuthority().equals(auth);
	}

	public Boolean hasAnyAuthority(String... authorities) {
		Boolean cond = false;
		for (String auth : authorities) {
			if (auth.equals(authority.getAuthority()))
				cond = true;
		}
		return cond;
	}
    public boolean equals (User u1){
        return (u1.getId().equals(this.getId()));
    }
}
