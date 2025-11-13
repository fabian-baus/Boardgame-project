package es.us.dp1.lx_yy_25_26.my_game.auth.payload.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Nationalized;
import org.springframework.format.annotation.NumberFormat;

@Getter
@Setter
public class SignupRequest {

	// User
	@NotBlank
	private String username;

	@NotBlank
	private String authority;

	@NotBlank
	private String password;

    @NotBlank
    @Email
    private String email;

    @NotBlank
    @NumberFormat
    private String age;

    @NotBlank
    private String nationality;

	//Both
	@NotBlank
	private String firstName;

	@NotBlank
	private String lastName;


	//Owner
	private String city;
	private String address;
	private String telephone;


}
