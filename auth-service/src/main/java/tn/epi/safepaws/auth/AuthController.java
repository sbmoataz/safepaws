package tn.epi.safepaws.auth;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Duration;
import java.time.Instant;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    public record SignUp(@NotBlank String username, @Email @NotBlank String email, @Size(min = 8, max = 72) String password) {}
    public record SignIn(@NotBlank String username, @NotBlank String password) {}
    public record Token(String accessToken, String tokenType, long expiresIn) {}

    private final AppUserRepository users;
    private final RoleRepository roles;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtEncoder jwtEncoder;

    public AuthController(AppUserRepository users, RoleRepository roles, PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager, JwtEncoder jwtEncoder) {
        this.users = users;
        this.roles = roles;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtEncoder = jwtEncoder;
    }

    /** Sign up : tout nouvel inscrit reçoit le rôle USER (jamais ADMIN). */
    @PostMapping("/signup")
    @ResponseStatus(HttpStatus.CREATED)
    public void signUp(@Valid @RequestBody SignUp request) {
        if (users.existsByUsernameOrEmail(request.username(), request.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Utilisateur ou e-mail déjà utilisé");
        }
        users.save(new AppUser(request.username(), request.email(),
                passwordEncoder.encode(request.password()), roles.findByName("USER").orElseThrow()));
    }

    /** Sign in : vérifie les identifiants puis génère un JWT valable 1 heure. */
    @PostMapping("/signin")
    public Token signIn(@Valid @RequestBody SignIn request) {
        Authentication auth;
        try {
            auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        } catch (AuthenticationException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Identifiants invalides");
        }
        var ttl = Duration.ofHours(1);
        var now = Instant.now();
        var claims = JwtClaimsSet.builder()
                .subject(auth.getName())
                .claim("email", users.findByUsername(auth.getName()).orElseThrow().getEmail())
                .issuedAt(now)
                .expiresAt(now.plus(ttl))
                .claim("roles", auth.getAuthorities().stream()
                        .map(a -> a.getAuthority())
                        .filter(a -> a.startsWith("ROLE_"))
                        .map(a -> a.substring(5))
                        .toList())
                .build();
        var header = JwsHeader.with(MacAlgorithm.HS256).build();
        var token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return new Token(token, "Bearer", ttl.toSeconds());
    }
}
