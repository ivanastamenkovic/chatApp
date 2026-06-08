package rs.ac.uns.ftn.backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterRequest {

    @NotBlank(message = "Korisničko ime je obavezno.")
    private String username;

    @NotBlank(message = "Lozinka je obavezna.")
    @Size(min = 6, message = "Lozinka mora imati najmanje 6 karaktera.")
    private String password;

    @NotBlank(message = "Ime je obavezno.")
    private String firstName;

    @NotBlank(message = "Prezime je obavezno.")
    private String lastName;

    @NotBlank(message = "Email je obavezan.")
    @Email(message = "Email nije validan.")
    private String email;

    private String phoneNumber;

    private String profilePicture;
}