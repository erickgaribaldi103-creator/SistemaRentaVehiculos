package mx.axity.rentas.security;

import mx.axity.rentas.model.Models.*;
import mx.axity.rentas.api.Requests.*;
import mx.axity.rentas.repository.RentasRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;
import java.util.Locale;

@Service
public class AuthService {
    private final RentasRepository repo;
    private final PasswordEncoder passwords;
    private final JwtEncoder tokens;
    public AuthService(RentasRepository repo,PasswordEncoder passwords,JwtEncoder tokens){this.repo=repo;this.passwords=passwords;this.tokens=tokens;}
    public LoginResponse login(Login x){
        Empleado e=repo.empleado(x.numero().trim().toUpperCase(Locale.ROOT))
            .orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Credenciales incorrectas"));
        if(!passwords.matches(x.password(),e.passwordHash()))throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Credenciales incorrectas");
        Instant now=Instant.now();
        long segundos=3600;
        JwtClaimsSet claims=JwtClaimsSet.builder().issuer(SecurityConfig.ISSUER).subject(e.numero())
            .issuedAt(now).expiresAt(now.plusSeconds(segundos)).claim("scope",e.rol()).build();
        String jwt=tokens.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(),claims)).getTokenValue();
        return new LoginResponse(jwt,"Bearer",segundos,e.numero(),e.nombre(),e.rol());
    }
    public Perfil perfil(String numero){
        Empleado e=repo.empleado(numero).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Empleado inválido"));
        return new Perfil(e.numero(),e.nombre(),e.rol());
    }
}
