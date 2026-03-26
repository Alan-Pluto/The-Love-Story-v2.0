package com.lovestory.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "app.security")
public class SecurityAlertProperties {

    private Boolean enabled = Boolean.TRUE;

    private Boolean attackDetectEnabled = Boolean.TRUE;

    private Integer authFailureThreshold = 5;

    private Integer authFailureWindowSeconds = 600;

    private Alert alert = new Alert();

    @Data
    public static class Alert {
        private String subjectPrefix = "[LoveStory Security]";
    }
}
