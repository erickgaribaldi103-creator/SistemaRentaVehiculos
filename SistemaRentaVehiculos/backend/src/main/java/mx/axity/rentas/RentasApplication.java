package mx.axity.rentas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import java.time.Clock;
import java.time.ZoneId;

@SpringBootApplication
public class RentasApplication {
    public static void main(String[] args) {
        SpringApplication.run(RentasApplication.class, args);
    }
    @Bean Clock businessClock() { return Clock.system(ZoneId.of("America/Mexico_City")); }
}
