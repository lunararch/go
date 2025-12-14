package be.kdg.ip3.go.config;

import lombok.Getter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Getter
@Configuration
@ConfigurationProperties(prefix = "ai-service")
public class AiServiceConfig {

    private String url = "http://host.docker.internal:3333";
    private String moveEndpoint = "/ai-player/move";
    private int timeoutMs = 10000;
    private boolean enabled = false;

    public void setUrl(String url) {
        this.url = url;
    }

    public void setMoveEndpoint(String moveEndpoint) {
        this.moveEndpoint = moveEndpoint;
    }

    public void setTimeoutMs(int timeoutMs) {
        this.timeoutMs = timeoutMs;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getMoveUrl() {
        return url + moveEndpoint;
    }

    @Bean
    public RestTemplate aiRestTemplate() {
        return new RestTemplate();
    }
}
