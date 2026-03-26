package com.lovestory.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lovestory.common.exception.BusinessException;
import com.lovestory.config.AiProperties;
import com.lovestory.dto.SiteAiChatRequest;
import com.lovestory.dto.SiteAiMessage;
import com.lovestory.service.AiChatService;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;
import okio.ByteString;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.TimeZone;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

@Service
@ConditionalOnExpression("'${app.ai.engine.active:direct}' == 'direct' and '${app.ai.direct.provider:glm}' == 'spark'")
/**
 * 文件总结：
 * 讯飞星火聊天服务实现，通过WebSocket建立会话并流式拼接模型返回文本。
 */
public class SparkAiChatServiceImpl implements AiChatService {

    private static final Logger log = LoggerFactory.getLogger(SparkAiChatServiceImpl.class);

    private final AiProperties aiProperties;
    private final ObjectMapper objectMapper;
    private volatile OkHttpClient httpClient;
    private volatile int httpClientTimeoutSeconds = -1;

    /**
     * 构造星火聊天服务并注入配置与JSON处理器。
     */
    public SparkAiChatServiceImpl(AiProperties aiProperties, ObjectMapper objectMapper) {
        this.aiProperties = aiProperties;
        this.objectMapper = objectMapper;
    }

    /**
     * 调用星火大模型完成一次聊天并返回聚合后的回答文本。
     */
    @Override
    public String chat(SiteAiChatRequest request) {
        validateConfig();
        AiProperties.Spark spark = aiProperties.getDirect().getSpark();

        String authUrl;
        try {
            authUrl = buildAuthUrl(spark.getHostUrl(), spark.getApiKey(), spark.getApiSecret());
        } catch (Exception ex) {
            throw new BusinessException("AI 鉴权失败: " + ex.getMessage());
        }

        String wsUrl = authUrl.replace("http://", "ws://").replace("https://", "wss://");
        Request wsRequest = new Request.Builder().url(wsUrl).build();
        OkHttpClient client = getHttpClient();

        CountDownLatch latch = new CountDownLatch(1);
        StringBuilder answerBuilder = new StringBuilder();
        AtomicReference<String> errorRef = new AtomicReference<>();

        WebSocket webSocket = client.newWebSocket(wsRequest, new WebSocketListener() {
            @Override
            /**
             * WebSocket连接建立后发送首帧请求。
             */
            public void onOpen(WebSocket webSocket, Response response) {
                try {
                    String payload = buildRequestBody(request);
                    log.info("[ai] provider=spark stage=request payload={}", safeLog(payload));
                    webSocket.send(payload);
                } catch (Exception ex) {
                    errorRef.set("AI 请求构建失败: " + ex.getMessage());
                    latch.countDown();
                }
            }

            @Override
            /**
             * 接收并解析服务端文本消息，按流式分片累积答案。
             */
            public void onMessage(WebSocket webSocket, String text) {
                try {
                    JsonNode root = objectMapper.readTree(text);
                    JsonNode header = root.path("header");
                    int code = header.path("code").asInt(0);
                    if (code != 0) {
                        String message = header.path("message").asText("");
                        if (StringUtils.hasText(message)) {
                            errorRef.set("AI 服务异常，错误码: " + code + "，原因: " + message);
                        } else {
                            errorRef.set("AI 服务异常，错误码: " + code);
                        }
                        latch.countDown();
                        webSocket.close(1000, "error");
                        return;
                    }

                    JsonNode textArray = root.path("payload").path("choices").path("text");
                    if (textArray.isArray()) {
                        for (JsonNode node : textArray) {
                            String chunk = node.path("content").asText("");
                            if (!chunk.isEmpty()) {
                                answerBuilder.append(chunk);
                            }
                        }
                    }

                    int status = header.path("status").asInt(0);
                    if (status == 2) {
                        latch.countDown();
                        webSocket.close(1000, "done");
                    }
                } catch (Exception ex) {
                    errorRef.set("AI 响应解析失败: " + ex.getMessage());
                    latch.countDown();
                    webSocket.close(1000, "error");
                }
            }

            @Override
            /**
             * 处理二进制消息，转为UTF-8文本后复用文本解析逻辑。
             */
            public void onMessage(WebSocket webSocket, ByteString bytes) {
                onMessage(webSocket, bytes.utf8());
            }

            @Override
            /**
             * 处理WebSocket异常并回传错误信息。
             */
            public void onFailure(WebSocket webSocket, Throwable t, Response response) {
                String error = t == null ? "unknown" : t.getMessage();
                log.warn("[ai] provider=spark stage=ws-failure error={}", error);
                errorRef.set("AI 连接失败: " + error);
                latch.countDown();
            }

            @Override
            /**
             * 处理服务端关闭请求并主动关闭连接。
             */
            public void onClosing(WebSocket webSocket, int code, String reason) {
                webSocket.close(code, reason);
            }
        });

        try {
            boolean completed = latch.await(Math.max(10, aiProperties.getDirect().getTimeoutSeconds()), TimeUnit.SECONDS);
            if (!completed) {
                webSocket.cancel();
                throw new BusinessException("AI 响应超时，请稍后重试");
            }
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new BusinessException("AI 请求被中断");
        }

        if (StringUtils.hasText(errorRef.get())) {
            throw new BusinessException(errorRef.get());
        }

        String answer = answerBuilder.toString().trim();
        log.info("[ai] provider=spark stage=response payload={}", safeLog(answer));
        if (!StringUtils.hasText(answer)) {
            throw new BusinessException("AI 未返回有效内容");
        }
        return answer;
    }

    /**
     * 校验星火模型连接与鉴权配置是否完整。
     */
    private void validateConfig() {
        AiProperties.Spark spark = aiProperties.getDirect().getSpark();
        if (spark == null
                || !StringUtils.hasText(spark.getHostUrl())
                || !StringUtils.hasText(spark.getDomain())
                || !StringUtils.hasText(spark.getAppId())
                || !StringUtils.hasText(spark.getApiKey())
                || !StringUtils.hasText(spark.getApiSecret())) {
            throw new BusinessException("请先在 application.yml 中配置 app.ai.direct.spark 参数");
        }
    }

    /**
     * 构建星火WebSocket请求体，包含会话参数与多轮消息。
     */
    private String buildRequestBody(SiteAiChatRequest request) throws Exception {
        AiProperties.Spark spark = aiProperties.getDirect().getSpark();
        Map<String, Object> root = new LinkedHashMap<>();

        Map<String, Object> header = new LinkedHashMap<>();
        header.put("app_id", spark.getAppId());
        header.put("uid", UUID.randomUUID().toString().replace("-", "").substring(0, 10));

        Map<String, Object> parameter = new LinkedHashMap<>();
        Map<String, Object> chat = new LinkedHashMap<>();
        chat.put("domain", spark.getDomain());
        chat.put("temperature", spark.getTemperature());
        chat.put("max_tokens", spark.getMaxTokens());
        parameter.put("chat", chat);

        List<Map<String, String>> textMessages = new ArrayList<>();
        if (request.getHistory() != null) {
            for (SiteAiMessage item : request.getHistory()) {
                if (!StringUtils.hasText(item.getContent())) {
                    continue;
                }
                String role = normalizeRole(item.getRole());
                Map<String, String> msg = new LinkedHashMap<>();
                msg.put("role", role);
                msg.put("content", item.getContent().trim());
                textMessages.add(msg);
            }
        }

        Map<String, String> userMessage = new LinkedHashMap<>();
        userMessage.put("role", "user");
        userMessage.put("content", request.getMessage().trim());
        textMessages.add(userMessage);

        Map<String, Object> payload = new LinkedHashMap<>();
        Map<String, Object> message = new LinkedHashMap<>();
        message.put("text", textMessages);
        payload.put("message", message);

        root.put("header", header);
        root.put("parameter", parameter);
        root.put("payload", payload);

        return objectMapper.writeValueAsString(root);
    }

    /**
     * 规范化历史消息角色。
     */
    private String normalizeRole(String role) {
        String normalized = role == null ? "" : role.trim().toLowerCase(Locale.ROOT);
        if ("assistant".equals(normalized) || "system".equals(normalized)) {
            return normalized;
        }
        return "user";
    }

    /**
     * 生成带鉴权参数的星火连接地址。
     */
    private String buildAuthUrl(String hostUrl, String apiKey, String apiSecret) throws Exception {
        URL url = new URL(hostUrl);

        SimpleDateFormat format = new SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss z", Locale.US);
        format.setTimeZone(TimeZone.getTimeZone("GMT"));
        String date = format.format(new Date());

        String preStr = "host: " + url.getHost() + "\n" +
                "date: " + date + "\n" +
                "GET " + url.getPath() + " HTTP/1.1";

        Mac mac = Mac.getInstance("HmacSHA256");
        SecretKeySpec spec = new SecretKeySpec(apiSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        mac.init(spec);
        byte[] signBytes = mac.doFinal(preStr.getBytes(StandardCharsets.UTF_8));
        String signature = Base64.getEncoder().encodeToString(signBytes);

        String authorization = String.format(
                "api_key=\"%s\", algorithm=\"%s\", headers=\"%s\", signature=\"%s\"",
                apiKey,
                "hmac-sha256",
                "host date request-line",
                signature);

        HttpUrl httpUrl = Objects.requireNonNull(HttpUrl.parse("https://" + url.getHost() + url.getPath()))
                .newBuilder()
                .addQueryParameter("authorization", Base64.getEncoder()
                        .encodeToString(authorization.getBytes(StandardCharsets.UTF_8)))
                .addQueryParameter("date", date)
                .addQueryParameter("host", url.getHost())
                .build();

        return httpUrl.toString();
    }

    private OkHttpClient getHttpClient() {
        int timeoutSeconds = Math.max(10, aiProperties.getDirect().getTimeoutSeconds());
        OkHttpClient local = httpClient;
        if (local != null && httpClientTimeoutSeconds == timeoutSeconds) {
            return local;
        }
        synchronized (this) {
            if (httpClient != null && httpClientTimeoutSeconds == timeoutSeconds) {
                return httpClient;
            }
            Duration timeout = Duration.ofSeconds(timeoutSeconds);
            httpClient = new OkHttpClient.Builder()
                    .connectTimeout(timeout)
                    .readTimeout(timeout)
                    .writeTimeout(timeout)
                    .build();
            httpClientTimeoutSeconds = timeoutSeconds;
            return httpClient;
        }
    }

    private String safeLog(String text) {
        if (text == null) {
            return "";
        }
        String normalized = text.replaceAll("\\r?\\n", "\\\\n");
        if (normalized.length() > 3000) {
            return normalized.substring(0, 3000) + "...(truncated)";
        }
        return normalized;
    }
}
