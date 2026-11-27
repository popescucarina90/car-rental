package ro.unibuc.carrental.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

import java.time.Clock;

@Configuration
@EnableAspectJAutoProxy
public class AppConfig {

    // Services read the current date from this clock, so tests can use a fixed date
    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }
}
