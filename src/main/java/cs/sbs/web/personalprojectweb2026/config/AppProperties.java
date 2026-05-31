package cs.sbs.web.personalprojectweb2026.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private Ai ai = new Ai();
    private Upload upload = new Upload();

    @Data
    public static class Ai {
        private boolean mockEnabled = true;
    }

    @Data
    public static class Upload {
        private String dir = "./uploads";
        private long maxSize = 10 * 1024 * 1024;
    }
}
