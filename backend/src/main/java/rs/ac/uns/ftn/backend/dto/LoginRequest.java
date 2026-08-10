package rs.ac.uns.ftn.backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class LoginRequest {

    @NotBlank(message = "Korisničko ime je obavezno.")
    private String username;

    @NotBlank(message = "Lozinka je obavezna.")
    private String password;
}