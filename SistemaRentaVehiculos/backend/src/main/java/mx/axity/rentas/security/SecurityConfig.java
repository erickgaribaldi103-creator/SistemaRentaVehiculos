package mx.axity.rentas.security;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.config.Customizer;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.security.SecureRandom;
import java.util.Base64;

@Configuration
public class SecurityConfig {
    public static final String ISSUER="axity-rentas-local";
    @Bean SecretKey jwtKey(@Value("${axity.jwt.secret:}") String configurado) {
        byte[] bytes;
        if(configurado.isBlank()){bytes=new byte[32];new SecureRandom().nextBytes(bytes);}
        else bytes=Base64.getDecoder().decode(configurado);
        if(bytes.length<32)throw new IllegalArgumentException("AXITY_JWT_SECRET requiere al menos 32 bytes en Base64");
        return new SecretKeySpec(bytes,"HmacSHA256");
    }
    @Bean JwtEncoder jwtEncoder(SecretKey key){return new NimbusJwtEncoder(new ImmutableSecret<>(key));}
    @Bean JwtDecoder jwtDecoder(SecretKey key){
        NimbusJwtDecoder decoder=NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(ISSUER));
        return decoder;
    }
    @Bean PasswordEncoder passwordEncoder(){return new BCryptPasswordEncoder();}
    @Bean SecurityFilterChain filterChain(HttpSecurity http)throws Exception {
        return http.csrf(AbstractHttpConfigurer::disable)
          .sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
          .authorizeHttpRequests(a->a.requestMatchers("/api/auth/login").permitAll()
              .requestMatchers("/api/**").hasAuthority("SCOPE_EMPLOYEE").anyRequest().denyAll())
          .oauth2ResourceServer(o->o.jwt(Customizer.withDefaults())).build();
    }
}
