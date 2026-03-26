package com.lovestory.common.cache;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Supplier;

@Service
/**
 * 文件总结：
 * Redis缓存访问服务，封装缓存读取、加载回填与按键/前缀失效能力。
 */
public class RedisCacheService {

    private static final Logger log = LoggerFactory.getLogger(RedisCacheService.class);

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    /**
     * 构造缓存服务并注入Redis与JSON序列化组件。
     */
    public RedisCacheService(StringRedisTemplate redisTemplate, ObjectMapper objectMapper) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    /**
     * 以Class类型读取缓存，未命中时加载并按TTL回写。
     */
    public <T> T getOrLoad(String key, Duration ttl, Class<T> type, Supplier<T> loader) {
        return getOrLoadInternal(key, ttl, loader, raw -> objectMapper.readValue(raw, type));
    }

    /**
     * 以泛型TypeReference读取缓存，未命中时加载并按TTL回写。
     */
    public <T> T getOrLoad(String key, Duration ttl, TypeReference<T> type, Supplier<T> loader) {
        return getOrLoadInternal(key, ttl, loader, raw -> objectMapper.readValue(raw, type));
    }

    /**
     * 删除指定缓存键。
     */
    public void evict(String key) {
        if (!StringUtils.hasText(key)) {
            return;
        }
        try {
            redisTemplate.delete(key);
        } catch (Exception e) {
            log.warn("redis evict failed, key={}", key, e);
        }
    }

    /**
     * 按前缀扫描并批量删除缓存键。
     */
    public void evictByPrefix(String prefix) {
        if (!StringUtils.hasText(prefix)) {
            return;
        }
        try {
            Set<String> keys = redisTemplate.execute((RedisConnection connection) -> {
                Set<String> matched = new HashSet<>();
                ScanOptions options = ScanOptions.scanOptions().match(prefix + "*").count(200).build();
                try (Cursor<byte[]> cursor = connection.keyCommands().scan(options)) {
                    while (cursor.hasNext()) {
                        matched.add(new String(cursor.next(), StandardCharsets.UTF_8));
                    }
                }
                return matched;
            });

            if (keys == null || keys.isEmpty()) {
                return;
            }
            redisTemplate.delete(keys);
        } catch (Exception e) {
            log.warn("redis evictByPrefix failed, prefix={}", prefix, e);
        }
    }

    private <T> T getOrLoadInternal(String key,
                                    Duration ttl,
                                    Supplier<T> loader,
                                    RedisParser<T> parser) {
        if (!StringUtils.hasText(key) || ttl == null || ttl.isNegative() || ttl.isZero()) {
            return loader.get();
        }

        try {
            String cached = redisTemplate.opsForValue().get(key);
            if (StringUtils.hasText(cached)) {
                return parser.parse(cached);
            }
        } catch (Exception e) {
            log.warn("redis read cache failed, key={}", key, e);
        }

        T loaded = loader.get();
        if (loaded == null) {
            return null;
        }

        try {
            String payload = objectMapper.writeValueAsString(loaded);
            redisTemplate.opsForValue().set(key, payload, ttl);
        } catch (Exception e) {
            log.warn("redis write cache failed, key={}", key, e);
        }

        return loaded;
    }

    @FunctionalInterface
    private interface RedisParser<T> {
        T parse(String raw) throws Exception;
    }
}
