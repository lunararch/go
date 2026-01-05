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

    private String url = "https://www.ai-player.team3.techtitans.be";
    private String moveEndpoint = "/ai-player/move";
    private int timeoutMs = 10000;
    private boolean enabled = true;
    private String apiKey = "2uxb-m9KzpslsrRZH-p2mBDTLWUEvtWokejaP2EY4VU";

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

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public String getMoveUrl() {
        return url + moveEndpoint;
    }

    @Bean
    public RestTemplate aiRestTemplate() {
        return new RestTemplate();
    }
}
