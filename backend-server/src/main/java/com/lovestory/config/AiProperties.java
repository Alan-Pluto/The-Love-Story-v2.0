package com.lovestory.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

@Data
@Component
@ConfigurationProperties(prefix = "app.ai")
public class AiProperties {
    private Engine engine = new Engine();

    private Direct direct = new Direct();
    private SpringAi springAi = new SpringAi();

    private Boolean attachmentUseBase64 = Boolean.TRUE;
    private String attachmentPublicBaseUrl;

    private String tempUploadDir = System.getProperty("java.io.tmpdir") + "/love-story-ai-temp";
    private Integer tempFileTtlSeconds = 1800;
    private Integer cleanupIntervalSeconds = 300;

    @Data
    public static class Engine {
        private String active = "direct";
    }

    @Data
    public static class Direct {
        private String provider = "glm";
        private Integer timeoutSeconds = 40;
        private Glm glm = new Glm();
        private Spark spark = new Spark();
    }

    @Data
    public static class Glm {
        private String baseUrl = "https://open.bigmodel.cn/api/paas/v4";
        private String model = "glm-4.6v-flash";
        private String apiKey;
        private Boolean thinkingEnabled = Boolean.FALSE;
        private Double temperature = 0.7D;
        private Integer maxTokens = 2048;
    }

    @Data
    public static class Spark {
        private String hostUrl = "https://spark-api.xf-yun.com/v1.1/chat";
        private String domain = "lite";
        private String appId;
        private String apiKey;
        private String apiSecret;
        private Double temperature = 0.7D;
        private Integer maxTokens = 2048;
    }

    @Data
    public static class SpringAi {
        private String provider = "glm";
        private Map<String, ProviderConfig> providers = defaultProviders();
        private String model;
        private Double temperature = 0.7D;
        private Integer maxTokens = 2048;
        private String systemPrompt;

        private Map<String, ProviderConfig> defaultProviders() {
            Map<String, ProviderConfig> defaults = new LinkedHashMap<>();
            defaults.put("glm", new ProviderConfig(
                "https://open.bigmodel.cn/api/paas/v4",
                null,
                "glm-4.6v-flash"
            ));
            defaults.put("spark", new ProviderConfig(
                "https://spark-api-open.xf-yun.com/v1",
                null,
                "4.0Ultra"
            ));
            return defaults;
        }
    }

    @Data
    public static class ProviderConfig {
        private String baseUrl;
        private String apiKey;
        private String model;

        public ProviderConfig() {
        }

        public ProviderConfig(String baseUrl, String apiKey, String model) {
            this.baseUrl = baseUrl;
            this.apiKey = apiKey;
            this.model = model;
        }
    }
}
