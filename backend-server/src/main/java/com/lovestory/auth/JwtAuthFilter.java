package com.lovestory.auth;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lovestory.config.SecurityAlertProperties;
import com.lovestory.common.response.ApiResponse;
import com.lovestory.service.SecurityEventService;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private static final String ADMIN_API_PREFIX = "/api/admin/";
    private static final String ADMIN_LOGIN_PATH = "/api/admin/auth/login";

    private final JwtTokenProvider jwtTokenProvider;
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    private final SecurityEventService securityEventService;
    private final SecurityAlertProperties securityAlertProperties;

    public JwtAuthFilter(JwtTokenProvider jwtTokenProvider,
                         StringRedisTemplate redisTemplate,
                         ObjectMapper objectMapper,
                         SecurityEventService securityEventService,
                         SecurityAlertProperties securityAlertProperties) {
        this.jwtTokenProvider = jwtTokenProvider;
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
        this.securityEventService = securityEventService;
        this.securityAlertProperties = securityAlertProperties;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        if (!StringUtils.hasText(path) || !path.startsWith(ADMIN_API_PREFIX)) {
            return true;
        }
        if (ADMIN_LOGIN_PATH.equals(path)) {
            return true;
        }
        return "OPTIONS".equalsIgnoreCase(request.getMethod());
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        try {
            String auth = request.getHeader("Authorization");
            if (!StringUtils.hasText(auth) || !auth.startsWith("Bearer ")) {
                recordAuthFailure(request, "missing or invalid Authorization header");
                writeUnauthorized(response, 4010, "未登录或登录已失效");
                return;
            }

            String token = auth.substring(7);
            String blackKey = "jwt:blacklist:" + token;
            if (Boolean.TRUE.equals(redisTemplate.hasKey(blackKey))) {
                recordAuthFailure(request, "token in blacklist");
                writeUnauthorized(response, 4011, "令牌已失效");
                return;
            }

            Claims claims;
            try {
                claims = jwtTokenProvider.parseClaims(token);
            } catch (Exception ex) {
                recordAuthFailure(request, "token parse failed");
                writeUnauthorized(response, 4012, "令牌无效");
                return;
            }

            AuthContext.setUserId(Long.valueOf(claims.getSubject()));
            filterChain.doFilter(request, response);
        } finally {
            AuthContext.clear();
        }
    }

    private void writeUnauthorized(HttpServletResponse response, int code, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setCharacterEncoding("UTF-8");
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write(objectMapper.writeValueAsString(ApiResponse.fail(code, message)));
    }

    private void recordAuthFailure(HttpServletRequest request, String detail) {
        if (!Boolean.TRUE.equals(securityAlertProperties.getEnabled())) {
            return;
        }

        String ip = resolveClientIp(request);
        String key = "security:auth:fail:" + ip;
        Long count = redisTemplate.opsForValue().increment(key);
        if (count != null && count == 1L) {
            long ttl = Math.max(60, securityAlertProperties.getAuthFailureWindowSeconds());
            redisTemplate.expire(key, ttl, TimeUnit.SECONDS);
        }

        long threshold = Math.max(1, securityAlertProperties.getAuthFailureThreshold());
        String risk = count != null && count >= threshold ? "HIGH" : "MEDIUM";
        securityEventService.recordAuthFailure(
                request.getMethod(),
                request.getRequestURI(),
                ip,
                request.getHeader("User-Agent"),
                detail + ", failCount=" + (count == null ? 0 : count),
                risk
        );
    }

    private String resolveClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (StringUtils.hasText(forwarded)) {
            return forwarded.split(",")[0].trim();
        }
        String realIp = request.getHeader("X-Real-IP");
        if (StringUtils.hasText(realIp)) {
            return realIp.trim();
        }
        return request.getRemoteAddr();
    }
}
