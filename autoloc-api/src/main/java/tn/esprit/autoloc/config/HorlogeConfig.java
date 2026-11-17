package tn.esprit.autoloc.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;

/**
 * Atelier 7 (mission 2) : la date du jour n'est plus écrite en dur (LocalDate.now()) mais
 * fournie par un bean Clock injecté. Pour simuler une date (ex. le 15 août) :
 * autoloc.date-simulee=2026-08-15 dans application.properties, ou un Clock.fixed(...) dans un test.
 */
@Configuration
public class HorlogeConfig {

    @Bean
    public Clock clock(@Value("${autoloc.date-simulee:}") String dateSimulee) {
        if (dateSimulee == null || dateSimulee.isBlank()) {
            return Clock.systemDefaultZone();
        }
        ZoneId zone = ZoneId.systemDefault();
        return Clock.fixed(LocalDate.parse(dateSimulee).atStartOfDay(zone).toInstant(), zone);
    }
}
