package com.lovestory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.type.TypeReference;
import com.lovestory.common.cache.RedisCacheService;
import com.lovestory.common.exception.BusinessException;
import com.lovestory.common.response.PageResult;
import com.lovestory.dto.SiteMessageCreateRequest;
import com.lovestory.entity.Message;
import com.lovestory.entity.MessageRule;
import com.lovestory.mapper.MessageMapper;
import com.lovestory.mapper.MessageRuleMapper;
import com.lovestory.service.MessageService;
import com.lovestory.service.SecurityEventService;
import com.lovestory.vo.MessageVO;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class MessageServiceImpl implements MessageService {

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final String SITE_MESSAGE_CACHE_PREFIX = "cache:site:messages:";
    private static final Duration SITE_MESSAGE_LIST_TTL = Duration.ofSeconds(30);
    private static final TypeReference<PageResult<MessageVO>> MESSAGE_PAGE_TYPE = new TypeReference<>() {
    };

    private final MessageMapper messageMapper;
    private final MessageRuleMapper messageRuleMapper;
    private final StringRedisTemplate redisTemplate;
    private final RedisCacheService redisCacheService;
    private final SecurityEventService securityEventService;

    public MessageServiceImpl(MessageMapper messageMapper,
                              MessageRuleMapper messageRuleMapper,
                              StringRedisTemplate redisTemplate,
                              RedisCacheService redisCacheService,
                              SecurityEventService securityEventService) {
        this.messageMapper = messageMapper;
        this.messageRuleMapper = messageRuleMapper;
        this.redisTemplate = redisTemplate;
        this.redisCacheService = redisCacheService;
        this.securityEventService = securityEventService;
    }

    @Override
    public PageResult<MessageVO> pageSiteMessages(long page, long pageSize) {
        String key = SITE_MESSAGE_CACHE_PREFIX + "page:" + page + ":" + pageSize;
        return redisCacheService.getOrLoad(key, SITE_MESSAGE_LIST_TTL, MESSAGE_PAGE_TYPE,
                () -> querySiteMessages(page, pageSize));
    }

    @Override
    public void createMessage(SiteMessageCreateRequest request, String clientIp) {
        checkRateLimit(clientIp);

        MessageRule rule = getRule();
        String content = request.getText().trim();

        if (content.length() > resolveMaxLength(rule)) {
            throw new BusinessException(4002, "留言长度超限");
        }

        SensitiveHit hit = validateSensitive(content, rule);
        if (hit != null) {
            securityEventService.recordSensitiveMessageBlocked(
                request.getQq().trim(),
                content,
                clientIp,
                "/api/site/messages",
                hit.detail
            );
            throw new BusinessException(hit.code, hit.message);
        }

        Message message = new Message();
        message.setName(request.getName().trim());
        message.setQq(request.getQq().trim());
        message.setText(content);
        message.setTime(LocalDateTime.now().format(TIME_FORMATTER));
        message.setIp(clientIp);
        message.setCity("未知");

        messageMapper.insert(message);
        redisCacheService.evictByPrefix(SITE_MESSAGE_CACHE_PREFIX);
    }

    @Override
    public PageResult<MessageVO> pageAdminMessages(long page, long pageSize, String keyword) {
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<Message>()
                .orderByDesc(Message::getId);

        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Message::getName, keyword)
                    .or().like(Message::getText, keyword)
                    .or().like(Message::getQq, keyword));
        }

        Page<Message> messagePage = messageMapper.selectPage(new Page<>(page, pageSize), wrapper);
        return toPageResult(messagePage);
    }

    @Override
    public void deleteMessage(Long id) {
        Message existing = messageMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(4041, "留言不存在");
        }
        messageMapper.deleteById(id);
        redisCacheService.evictByPrefix(SITE_MESSAGE_CACHE_PREFIX);
    }

    private PageResult<MessageVO> querySiteMessages(long page, long pageSize) {
        Page<Message> messagePage = messageMapper.selectPage(new Page<>(page, pageSize),
                new LambdaQueryWrapper<Message>().orderByDesc(Message::getId));
        return toPageResult(messagePage);
    }

    private PageResult<MessageVO> toPageResult(Page<Message> pageData) {
        List<MessageVO> records = pageData.getRecords() == null
                ? Collections.emptyList()
                : pageData.getRecords().stream().map(this::toVO).collect(Collectors.toList());
        return new PageResult<>(pageData.getTotal(), pageData.getCurrent(), pageData.getSize(), records);
    }

    private MessageVO toVO(Message message) {
        MessageVO vo = new MessageVO();
        BeanUtils.copyProperties(message, vo);
        return vo;
    }

    private void checkRateLimit(String clientIp) {
        String ip = StringUtils.hasText(clientIp) ? clientIp : "unknown";
        String key = "msg:limit:" + ip;
        Long count = redisTemplate.opsForValue().increment(key);
        if (count != null && count == 1L) {
            redisTemplate.expire(key, 60, TimeUnit.SECONDS);
        }
        if (count != null && count > 5L) {
            throw new BusinessException(4290, "操作过于频繁，请稍后再试");
        }
    }

    private MessageRule getRule() {
        MessageRule rule = messageRuleMapper.selectById(1L);
        if (rule == null) {
            return new MessageRule();
        }
        return rule;
    }

    private int resolveMaxLength(MessageRule rule) {
        if (rule == null || !StringUtils.hasText(rule.getJiequ())) {
            return 100;
        }
        try {
            return Integer.parseInt(rule.getJiequ());
        } catch (NumberFormatException ignore) {
            return 100;
        }
    }

    private SensitiveHit validateSensitive(String text, MessageRule rule) {
        if (rule == null || !StringUtils.hasText(text)) {
            return null;
        }

        String textLower = text.toLowerCase(Locale.ROOT);

        if (StringUtils.hasText(rule.getLanjie())) {
            char[] chars = rule.getLanjie().toCharArray();
            for (char c : chars) {
                if (!Character.isWhitespace(c) && text.indexOf(c) >= 0) {
                    return new SensitiveHit(4003, "留言包含非法字符", "blocked by illegal character: " + c);
                }
            }
        }

        List<String> sensitiveWords = parseSensitiveWords(rule.getLanjiezf());
        for (String word : sensitiveWords) {
            if (textLower.contains(word.toLowerCase(Locale.ROOT))) {
                return new SensitiveHit(4004, "留言包含敏感词", "blocked by sensitive word: " + word);
            }
        }
        return null;
    }

    private static class SensitiveHit {
        private final int code;
        private final String message;
        private final String detail;

        private SensitiveHit(int code, String message, String detail) {
            this.code = code;
            this.message = message;
            this.detail = detail;
        }
    }

    private List<String> parseSensitiveWords(String raw) {
        if (!StringUtils.hasText(raw)) {
            return Collections.emptyList();
        }

        String source = raw.trim();
        String[] parts = source.split("[\\s,，|/;；]+");
        List<String> words = new ArrayList<>();
        for (String part : parts) {
            String item = part.trim();
            if (item.isEmpty()) {
                continue;
            }
            words.add(item);
        }

        Set<String> dedup = new LinkedHashSet<>(words);
        return new ArrayList<>(dedup);
    }
}
