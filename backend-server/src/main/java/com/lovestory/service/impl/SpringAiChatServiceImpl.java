package com.lovestory.service.impl;

import com.lovestory.common.exception.BusinessException;
import com.lovestory.config.AiProperties;
import com.lovestory.dto.SiteAiChatRequest;
import com.lovestory.dto.SiteAiMessage;
import com.lovestory.service.AiChatService;
import com.lovestory.service.TempAiAttachmentService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
@ConditionalOnExpression("'${app.ai.engine.active:direct}' == 'spring-ai'")
/**
 * 文件总结：
 * 基于 Spring AI 的聊天实现，用于与 direct 引擎并行存在并可通过配置切换。
 */
public class SpringAiChatServiceImpl implements AiChatService {

    private static final int MAX_INLINE_TEXT_LENGTH = 12000;
    private static final Set<String> INLINE_TEXT_EXTENSIONS = Set.of(
            "txt", "md", "markdown", "csv", "json", "xml", "html", "htm", "log", "yaml", "yml"
    );

    private final ChatClient.Builder chatClientBuilder;
    private final AiProperties aiProperties;
    private final TempAiAttachmentService tempAiAttachmentService;

    public SpringAiChatServiceImpl(ChatClient.Builder chatClientBuilder,
                                   AiProperties aiProperties,
                                   TempAiAttachmentService tempAiAttachmentService) {
        this.chatClientBuilder = chatClientBuilder;
        this.aiProperties = aiProperties;
        this.tempAiAttachmentService = tempAiAttachmentService;
    }

    @Override
    public String chat(SiteAiChatRequest request) {
        validateRequest(request);
        List<Message> messages = buildMessages(request);

        OpenAiChatOptions options = OpenAiChatOptions.builder()
            .model(resolveModel())
                .temperature(aiProperties.getSpringAi().getTemperature())
                .maxTokens(aiProperties.getSpringAi().getMaxTokens())
                .build();

        try {
            ChatClient chatClient = chatClientBuilder.build();
            ChatResponse response = chatClient.prompt(new Prompt(messages, options)).call().chatResponse();
            if (response == null
                    || response.getResult() == null
                    || response.getResult().getOutput() == null
                    || !StringUtils.hasText(response.getResult().getOutput().getText())) {
                throw new BusinessException("AI 未返回有效内容");
            }
            return response.getResult().getOutput().getText().trim();
        } catch (BusinessException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new BusinessException(resolveFriendlyErrorMessage(ex));
        }
    }

    private String resolveFriendlyErrorMessage(Exception ex) {
        String message = ex == null || ex.getMessage() == null ? "" : ex.getMessage();
        String normalized = message.toLowerCase(Locale.ROOT);

        if (normalized.contains("429")
                || normalized.contains("\"1305\"")
                || normalized.contains("访问量过大")
                || normalized.contains("rate limit")) {
            return "当前访问量较大，请稍后再试";
        }
        if (normalized.contains("timeout") || normalized.contains("timed out")) {
            return "AI 服务响应超时，请稍后重试";
        }
        if (normalized.contains("401")
                || normalized.contains("403")
                || normalized.contains("unauthorized")
                || normalized.contains("forbidden")
                || normalized.contains("api key")) {
            return "AI 服务鉴权失败，请联系管理员检查密钥配置";
        }
        if (normalized.contains("404") || normalized.contains("not found")) {
            return "AI 服务地址配置异常，请联系管理员检查模型网关配置";
        }
        return "AI 服务暂时不可用，请稍后再试";
    }

    private List<Message> buildMessages(SiteAiChatRequest request) {
        List<Message> messages = new ArrayList<>();

        if (StringUtils.hasText(aiProperties.getSpringAi().getSystemPrompt())) {
            messages.add(new SystemMessage(aiProperties.getSpringAi().getSystemPrompt().trim()));
        }

        if (request.getHistory() != null) {
            for (SiteAiMessage item : request.getHistory()) {
                if (!StringUtils.hasText(item.getContent())) {
                    continue;
                }
                String content = item.getContent().trim();
                String role = normalizeRole(item.getRole());
                if ("assistant".equals(role)) {
                    messages.add(new AssistantMessage(content));
                } else if ("system".equals(role)) {
                    messages.add(new SystemMessage(content));
                } else {
                    messages.add(new UserMessage(content));
                }
            }
        }

        String userText = buildUserTextWithAttachments(request);
        messages.add(new UserMessage(userText));
        return messages;
    }

    private String buildUserTextWithAttachments(SiteAiChatRequest request) {
        StringBuilder sb = new StringBuilder();

        if (request.getAttachmentIds() != null) {
            for (String fileId : request.getAttachmentIds()) {
                if (!StringUtils.hasText(fileId)) {
                    continue;
                }
                appendAttachmentAsText(sb, fileId.trim());
            }
        }

        if (sb.length() > 0) {
            sb.append("\n\n");
        }
        sb.append(request.getMessage().trim());
        return sb.toString();
    }

    private void appendAttachmentAsText(StringBuilder sb, String fileId) {
        TempAiAttachmentService.LoadedAttachment attachment = tempAiAttachmentService.load(fileId);
        String fileName = safeFileName(attachment.getFileName());
        String contentType = normalizeContentType(attachment.getContentType());

        if (contentType.startsWith("image/")) {
            String url = resolveImageReference(fileId, attachment, contentType);
            sb.append("【图片附件: ").append(fileName).append("】\n")
                    .append("请结合以下图片链接理解用户问题: ").append(url).append("\n");
            return;
        }

        String text = readInlineTextAttachment(attachment, contentType);
        sb.append("【文本附件: ").append(fileName).append("】\n")
                .append(text).append("\n");
    }

    private String resolveImageReference(String fileId,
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
            throw new BusinessException("图片附件读取失败: " + ex.getMessage());
        }
    }

    private String buildPublicAttachmentUrl(String fileId) {
        String base = aiProperties.getAttachmentPublicBaseUrl();
        if (!StringUtils.hasText(base)) {
            throw new BusinessException("当前配置为 URL 附件模式，请先配置 app.ai.attachment-public-base-url，或开启 app.ai.attachment-use-base64");
        }
        return base.replaceAll("/+$", "") + "/api/site/ai/files/" + fileId;
    }

    private String readInlineTextAttachment(TempAiAttachmentService.LoadedAttachment attachment,
                                            String contentType) {
        String fileName = safeFileName(attachment.getFileName());
        String extension = extractExtension(fileName);
        boolean textLike = contentType.startsWith("text/") || INLINE_TEXT_EXTENSIONS.contains(extension);
        if (!textLike) {
            throw new BusinessException("Spring AI 模式下非文本附件暂不支持内联解析，请上传 txt/csv/json 等文本文件");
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

    private void validateRequest(SiteAiChatRequest request) {
        if (request == null || !StringUtils.hasText(request.getMessage())) {
            throw new BusinessException("消息内容不能为空");
        }
        if (!StringUtils.hasText(resolveModel())) {
            throw new BusinessException("请先配置 app.ai.spring-ai.model，或补齐 provider 对应模型参数");
        }
    }

    private String resolveModel() {
        AiProperties.SpringAi springAi = aiProperties.getSpringAi();
        AiProperties.ProviderConfig providerConfig = resolveProviderConfig();

        if (springAi != null && StringUtils.hasText(springAi.getModel())) {
            return springAi.getModel().trim();
        }

        if (providerConfig != null && StringUtils.hasText(providerConfig.getModel())) {
            return providerConfig.getModel().trim();
        }
        return "";
    }

    private AiProperties.ProviderConfig resolveProviderConfig() {
        AiProperties.SpringAi springAi = aiProperties.getSpringAi();
        if (springAi == null) {
            return null;
        }

        String provider = springAi.getProvider();
        if (!StringUtils.hasText(provider)) {
            provider = "glm";
        }

        String normalized = provider == null ? "" : provider.trim().toLowerCase(Locale.ROOT);
        Map<String, AiProperties.ProviderConfig> providers = springAi.getProviders();
        if (providers == null || providers.isEmpty()) {
            return null;
        }

        AiProperties.ProviderConfig selected = providers.get(normalized);
        if (selected != null) {
            return selected;
        }

        return providers.get("glm");
    }

    private String normalizeRole(String role) {
        String normalized = role == null ? "" : role.trim().toLowerCase(Locale.ROOT);
        if ("assistant".equals(normalized) || "system".equals(normalized)) {
            return normalized;
        }
        return "user";
    }

    private String safeFileName(String fileName) {
        if (!StringUtils.hasText(fileName)) {
            return "未命名文件";
        }
        return fileName.trim();
    }

    private String extractExtension(String fileName) {
        int idx = fileName.lastIndexOf('.');
        if (idx < 0 || idx == fileName.length() - 1) {
            return "";
        }
        return fileName.substring(idx + 1).toLowerCase(Locale.ROOT);
    }

    private String normalizeContentType(String contentType) {
        if (!StringUtils.hasText(contentType)) {
            return "application/octet-stream";
        }
        return contentType.trim().toLowerCase(Locale.ROOT);
    }
}
