package com.lovestory.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lovestory.common.exception.BusinessException;
import com.lovestory.config.AiProperties;
import com.lovestory.dto.SiteAiChatRequest;
import com.lovestory.dto.SiteAiMessage;
import com.lovestory.service.AiChatService;
import com.lovestory.service.TempAiAttachmentService;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
@ConditionalOnExpression("'${app.ai.engine.active:direct}' == 'direct' and '${app.ai.direct.provider:glm}' == 'glm'")
/**
 * 文件总结：
 * GLM 聊天服务实现，负责组装多轮对话与附件上下文并调用 GLM Chat Completions 接口。
 */
public class GlmAiChatServiceImpl implements AiChatService {

    private static final Logger log = LoggerFactory.getLogger(GlmAiChatServiceImpl.class);

    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");
    private static final int MAX_INLINE_TEXT_LENGTH = 12000;
    private static final Set<String> INLINE_TEXT_EXTENSIONS = Set.of(
            "txt", "md", "markdown", "csv", "json", "xml", "html", "htm", "log", "yaml", "yml"
    );

    private final AiProperties aiProperties;
    private final ObjectMapper objectMapper;
    private final TempAiAttachmentService tempAiAttachmentService;
    private volatile OkHttpClient httpClient;
    private volatile int httpClientTimeoutSeconds = -1;

    public GlmAiChatServiceImpl(AiProperties aiProperties,
                                ObjectMapper objectMapper,
                                TempAiAttachmentService tempAiAttachmentService) {
        this.aiProperties = aiProperties;
        this.objectMapper = objectMapper;
        this.tempAiAttachmentService = tempAiAttachmentService;
    }

    /**
     * 调用GLM模型完成一次聊天请求并返回AI回答文本。
     */
    @Override
    public String chat(SiteAiChatRequest request) {
        validateConfig();
        AiProperties.Glm glm = aiProperties.getDirect().getGlm();

        String requestBody;
        try {
            requestBody = objectMapper.writeValueAsString(buildRequestPayload(request));
            log.info("[ai] provider=glm stage=request payload={}", safeLog(requestBody));
        } catch (Exception ex) {
            throw new BusinessException("AI 请求构建失败: " + ex.getMessage());
        }

        OkHttpClient client = getHttpClient();

        String chatUrl = glm.getBaseUrl().replaceAll("/+$", "") + "/chat/completions";
        Request httpRequest = new Request.Builder()
                .url(chatUrl)
            .addHeader("Authorization", "Bearer " + glm.getApiKey().trim())
                .addHeader("Content-Type", "application/json")
                .post(RequestBody.create(requestBody, JSON))
                .build();

        try (Response response = client.newCall(httpRequest).execute()) {
            String body = response.body() == null ? "" : response.body().string();
            log.info("[ai] provider=glm stage=response payload={}", safeLog(body));
            if (!response.isSuccessful()) {
                String detail = parseErrorMessage(body);
                if (!StringUtils.hasText(detail)) {
                    detail = "HTTP " + response.code();
                }
                throw new BusinessException("AI 服务调用失败: " + detail);
            }

            String answer = parseAnswer(body);
            if (!StringUtils.hasText(answer)) {
                throw new BusinessException("AI 未返回有效内容");
            }
            return answer;
        } catch (BusinessException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new BusinessException("AI 调用失败: " + ex.getMessage());
        }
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

    /**
     * 校验GLM提供商配置是否完整可用。
     */
    private void validateConfig() {
        AiProperties.Glm glm = aiProperties.getDirect().getGlm();
        if (glm == null
                || !StringUtils.hasText(glm.getBaseUrl())
                || !StringUtils.hasText(glm.getModel())
                || !StringUtils.hasText(glm.getApiKey())) {
            throw new BusinessException("请先在 application.yml 中配置 app.ai.direct.glm 参数");
        }
    }

    /**
     * 按GLM协议组装聊天请求体。
     */
    private Map<String, Object> buildRequestPayload(SiteAiChatRequest request) {
        AiProperties.Glm glm = aiProperties.getDirect().getGlm();
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("model", glm.getModel());
        root.put("temperature", glm.getTemperature());
        int maxTokens = request.getMaxTokens() != null ? Math.max(1, request.getMaxTokens()) : glm.getMaxTokens();
        root.put("max_tokens", maxTokens);

        if (Boolean.TRUE.equals(glm.getThinkingEnabled())) {
            Map<String, Object> thinking = new LinkedHashMap<>();
            thinking.put("type", "enabled");
            root.put("thinking", thinking);
        }

        List<Object> messages = new ArrayList<>();
        if (request.getHistory() != null) {
            for (SiteAiMessage item : request.getHistory()) {
                if (!StringUtils.hasText(item.getContent())) {
                    continue;
                }
                Map<String, Object> message = new LinkedHashMap<>();
                message.put("role", normalizeRole(item.getRole()));
                message.put("content", item.getContent().trim());
                messages.add(message);
            }
        }

        Map<String, Object> currentMessage = new LinkedHashMap<>();
        currentMessage.put("role", "user");
        currentMessage.put("content", buildUserContent(request));
        messages.add(currentMessage);

        root.put("messages", messages);
        return root;
    }

    /**
     * 构建当前用户输入内容，包含附件片段与文本消息。
     */
    private List<Map<String, Object>> buildUserContent(SiteAiChatRequest request) {
        List<Map<String, Object>> content = new ArrayList<>();

        if (request.getAttachmentIds() != null) {
            for (String fileId : request.getAttachmentIds()) {
                if (!StringUtils.hasText(fileId)) {
                    continue;
                }
                appendAttachment(content, fileId.trim());
            }
        }

        Map<String, Object> text = new LinkedHashMap<>();
        text.put("type", "text");
        text.put("text", request.getMessage().trim());
        content.add(text);
        return content;
    }

    /**
     * 将单个附件转换为GLM可识别的内容片段并追加到消息列表。
     */
    private void appendAttachment(List<Map<String, Object>> content, String fileId) {
        TempAiAttachmentService.LoadedAttachment attachment = tempAiAttachmentService.load(fileId);
        String contentType = normalizeContentType(attachment.getContentType());
        boolean image = contentType.startsWith("image/");
        if (image) {
            String url = resolveImageUrl(fileId, attachment, contentType);
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("url", url);
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("type", "image_url");
            item.put("image_url", payload);
            content.add(item);
            return;
        }

        if (Boolean.TRUE.equals(aiProperties.getAttachmentUseBase64())) {
            String textContent = readInlineTextAttachment(attachment, contentType);
            Map<String, Object> textItem = new LinkedHashMap<>();
            textItem.put("type", "text");
            textItem.put("text", "【附件: " + safeFileName(attachment.getFileName()) + "】\n" + textContent);
            content.add(textItem);
            return;
        }

        String url = buildPublicAttachmentUrl(fileId);
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("url", url);
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("type", "file_url");
        item.put("file_url", payload);
        content.add(item);
    }

    private String resolveImageUrl(String fileId,
                                   TempAiAttachmentService.LoadedAttachment attachment,
                                   String contentType) {
        if (Boolean.FALSE.equals(aiProperties.getAttachmentUseBase64())) {
            return buildPublicAttachmentUrl(fileId);
        }

        try (InputStream inputStream = attachment.getResource().getInputStream()) {
            byte[] bytes = inputStream.readAllBytes();
            String base64 = Base64.getEncoder().encodeToString(bytes);
            return "data:" + contentType + ";base64," + base64;
        } catch (Exception ex) {
            throw new BusinessException("附件读取失败: " + ex.getMessage());
        }
    }

    /**
        * 生成附件公网访问地址供模型拉取。
     */
    private String buildPublicAttachmentUrl(String fileId) {
        String base = aiProperties.getAttachmentPublicBaseUrl();
        if (!StringUtils.hasText(base)) {
            throw new BusinessException("文件附件需要公网URL，请配置 app.ai.attachment-public-base-url，或开启 attachment-use-base64 并上传 txt/csv/json 等文本文件");
        }
        return base.replaceAll("/+$", "") + "/api/site/ai/files/" + fileId;
    }

    private String readInlineTextAttachment(TempAiAttachmentService.LoadedAttachment attachment,
                                            String contentType) {
        String fileName = safeFileName(attachment.getFileName());
        String extension = extractExtension(fileName);
        boolean textLike = contentType.startsWith("text/") || INLINE_TEXT_EXTENSIONS.contains(extension);
        if (!textLike) {
            throw new BusinessException("当前仅支持在 attachment-use-base64=true 下解析文本文件（txt/md/csv/json/xml等），该文件请改为公网URL模式");
        }

        try (InputStream inputStream = attachment.getResource().getInputStream()) {
            byte[] bytes = inputStream.readAllBytes();
            String text = new String(bytes, StandardCharsets.UTF_8).trim();
            if (!StringUtils.hasText(text)) {
                return "（附件内容为空）";
            }
            if (text.length() > MAX_INLINE_TEXT_LENGTH) {
                return text.substring(0, MAX_INLINE_TEXT_LENGTH) + "\n...(内容过长，已截断)";
            }
            return text;
        } catch (Exception ex) {
            throw new BusinessException("文本附件读取失败: " + ex.getMessage());
        }
    }

    /**
        * 对附件文件名做空值保护。
     */
    private String safeFileName(String fileName) {
        if (!StringUtils.hasText(fileName)) {
            return "未命名文件";
        }
        return fileName.trim();
    }

    /**
     * 提取文件扩展名（小写）。
     */
    private String extractExtension(String fileName) {
        int idx = fileName.lastIndexOf('.');
        if (idx < 0 || idx == fileName.length() - 1) {
            return "";
        }
        return fileName.substring(idx + 1).toLowerCase(Locale.ROOT);
    }

    /**
     * 规范化附件Content-Type，缺省回退为二进制流。
     */
    private String normalizeContentType(String contentType) {
        if (!StringUtils.hasText(contentType)) {
            return "application/octet-stream";
        }
        return contentType.trim().toLowerCase(Locale.ROOT);
    }

    private String safeLog(String text) {
        if (text == null) {
            return "";
        }
        String normalized = text.replaceAll("\\r?\\n", "\\\\n");
        if (normalized.length() > 6000) {
            return normalized.substring(0, 6000) + "...(truncated)";
        }
        return normalized;
    }

    /**
     * 规范化历史消息角色，仅允许assistant/system/user。
     */
    private String normalizeRole(String role) {
        String normalized = role == null ? "" : role.trim().toLowerCase(Locale.ROOT);
        if ("assistant".equals(normalized) || "system".equals(normalized)) {
            return normalized;
        }
        return "user";
    }

    /**
     * 解析GLM响应体中的最终回答文本。
     */
    private String parseAnswer(String body) throws Exception {
        if (!StringUtils.hasText(body)) {
            return "";
        }

        JsonNode root = objectMapper.readTree(body);
        JsonNode errorNode = root.path("error");
        if (!errorNode.isMissingNode() && !errorNode.isNull()) {
            String message = errorNode.path("message").asText("");
            if (!StringUtils.hasText(message)) {
                message = "AI 服务返回错误";
            }
            throw new BusinessException(message);
        }

        JsonNode contentNode = root.path("choices").path(0).path("message").path("content");
        if (contentNode.isTextual()) {
            return contentNode.asText("").trim();
        }

        if (contentNode.isArray()) {
            StringBuilder answer = new StringBuilder();
            for (JsonNode node : contentNode) {
                if (node.isTextual()) {
                    answer.append(node.asText(""));
                    continue;
                }
                String text = node.path("text").asText("");
                if (StringUtils.hasText(text)) {
                    answer.append(text);
                }
            }
            return answer.toString().trim();
        }

        if (contentNode.isObject()) {
            String text = contentNode.path("text").asText("");
            return text.trim();
        }

        JsonNode fallback = root.path("choices").path(0).path("text");
        if (fallback.isTextual()) {
            return fallback.asText("").trim();
        }
        return "";
    }

    /**
     * 尝试从错误响应中提取可读错误信息。
     */
    private String parseErrorMessage(String body) {
        if (!StringUtils.hasText(body)) {
            return "";
        }
        try {
            JsonNode root = objectMapper.readTree(body);
            JsonNode errorNode = root.path("error");
            if (!errorNode.isMissingNode() && !errorNode.isNull()) {
                String code = errorNode.path("code").asText("");
                String message = errorNode.path("message").asText("");
                if (StringUtils.hasText(code) && StringUtils.hasText(message)) {
                    return code + " - " + message;
                }
                if (StringUtils.hasText(message)) {
                    return message;
                }
            }
        } catch (Exception ignored) {
        }
        return "";
    }
}
