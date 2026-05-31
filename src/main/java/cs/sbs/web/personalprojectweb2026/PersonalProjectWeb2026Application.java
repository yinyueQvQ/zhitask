package cs.sbs.web.personalprojectweb2026;

import cs.sbs.web.personalprojectweb2026.config.AppProperties;
import cs.sbs.web.personalprojectweb2026.security.JwtProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties({JwtProperties.class, AppProperties.class})
public class PersonalProjectWeb2026Application {

    public static void main(String[] args) {
        SpringApplication.run(PersonalProjectWeb2026Application.class, args);
    }
}
