package com.lovestory.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;
import org.springframework.util.StringUtils;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 文件总结：
 * 在应用启动早期按 app.ai.spring-ai.provider 选择对应 provider 配置，
 * 并注入 spring.ai.openai.base-url / spring.ai.openai.api-key，避免多模型下手工同步与歧义。
 */
public class SpringAiProviderEnvironmentPostProcessor implements EnvironmentPostProcessor, Ordered {

    private static final String SOURCE_NAME = "springAiProviderOverrides";
    private static final String DIRECT_MODE_PLACEHOLDER_API_KEY = "direct-mode-placeholder";

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        String engine = trim(environment.getProperty("app.ai.engine.active"));
        boolean springAiActive = "spring-ai".equalsIgnoreCase(engine);

        String provider = resolveProvider(environment);

        String providerPrefix = "app.ai.spring-ai.providers." + provider + ".";
        String selectedBaseUrl = trim(environment.getProperty(providerPrefix + "base-url"));
        String selectedApiKey = trim(environment.getProperty(providerPrefix + "api-key"));
        String configuredBaseUrl = trim(environment.getProperty("spring.ai.openai.base-url"));
        String configuredApiKey = trim(environment.getProperty("spring.ai.openai.api-key"));
        String configuredChatCompletionsPath = trim(environment.getProperty("spring.ai.openai.chat.completions-path"));

        Map<String, Object> overrides = new LinkedHashMap<>();
        // Only backfill when official Spring AI connection properties are absent.
        if (!StringUtils.hasText(configuredBaseUrl) && StringUtils.hasText(selectedBaseUrl)) {
            overrides.put("spring.ai.openai.base-url", selectedBaseUrl);
        }
        if (!StringUtils.hasText(configuredApiKey) && StringUtils.hasText(selectedApiKey)) {
            overrides.put("spring.ai.openai.api-key", selectedApiKey);
        } else if (!StringUtils.hasText(configuredApiKey) && !springAiActive) {
            // In direct mode, Spring AI OpenAI auto-config still initializes and requires api-key.
            // Use a placeholder to avoid startup failure while keeping spring-ai mode strict.
            overrides.put("spring.ai.openai.api-key", DIRECT_MODE_PLACEHOLDER_API_KEY);
        }
        if (!StringUtils.hasText(configuredChatCompletionsPath)) {
            String effectiveBaseUrl = StringUtils.hasText(configuredBaseUrl) ? configuredBaseUrl : selectedBaseUrl;
            String defaultPath = resolveDefaultChatCompletionsPath(provider, effectiveBaseUrl);
            if (StringUtils.hasText(defaultPath)) {
                overrides.put("spring.ai.openai.chat.completions-path", defaultPath);
            }
        }
        overrides.put("app.ai.spring-ai.effective-provider", provider);

        if (overrides.isEmpty()) {
            return;
        }

        if (environment.getPropertySources().contains(SOURCE_NAME)) {
            environment.getPropertySources().replace(SOURCE_NAME, new MapPropertySource(SOURCE_NAME, overrides));
            return;
        }
        environment.getPropertySources().addFirst(new MapPropertySource(SOURCE_NAME, overrides));
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE + 20;
    }

    private String trim(String value) {
        if (!StringUtils.hasText(value)) {
            return "";
        }
        return value.trim();
    }

    private String resolveProvider(ConfigurableEnvironment environment) {
        String configured = trim(environment.getProperty("app.ai.spring-ai.provider")).toLowerCase();
        if (!StringUtils.hasText(configured)) {
            configured = "glm";
        }
        if (hasProviderConfig(environment, configured)) {
            return configured;
        }
        if (hasProviderConfig(environment, "glm")) {
            return "glm";
        }
        if (hasProviderConfig(environment, "spark")) {
            return "spark";
        }
        return configured;
    }

    private boolean hasProviderConfig(ConfigurableEnvironment environment, String provider) {
        if (!StringUtils.hasText(provider)) {
            return false;
        }
        String prefix = "app.ai.spring-ai.providers." + provider.toLowerCase() + ".";
        return StringUtils.hasText(trim(environment.getProperty(prefix + "base-url")));
    }

    private String resolveDefaultChatCompletionsPath(String provider, String baseUrl) {
        String normalized = provider == null ? "" : provider.trim().toLowerCase();
        String normalizedBase = baseUrl == null ? "" : baseUrl.trim().toLowerCase();
        if ("spark".equals(normalized)) {
            // If base-url already ends with /v1, avoid /v1/v1 duplication.
            if (normalizedBase.endsWith("/v1") || normalizedBase.endsWith("/v1/")) {
                return "/chat/completions";
            }
            return "/v1/chat/completions";
        }
        if ("glm".equals(normalized)) {
            return "/chat/completions";
        }
        // Fallback to OpenAI standard path for new providers.
        return "/v1/chat/completions";
    }
}
