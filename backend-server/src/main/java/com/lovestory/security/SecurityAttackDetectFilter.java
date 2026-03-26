package com.lovestory.security;

import com.lovestory.config.SecurityAlertProperties;
import com.lovestory.service.SecurityEventService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class SecurityAttackDetectFilter extends OncePerRequestFilter {

    private static final Map<Pattern, String> RISK_PATTERNS = new LinkedHashMap<>();

    static {
        RISK_PATTERNS.put(Pattern.compile("(?i)(union\\s+select|or\\s+1=1|sleep\\s*\\(|benchmark\\s*\\(|information_schema|load_file\\s*\\(|into\\s+outfile)"), "CRITICAL");
        RISK_PATTERNS.put(Pattern.compile("(?i)(<script|javascript:|onerror\\s*=|onload\\s*=|\\.\\./|%2e%2e%2f|/etc/passwd|cmd\\.exe|/wp-admin|\\.env)"), "HIGH");
        RISK_PATTERNS.put(Pattern.compile("(?i)(select\\s+.+from|insert\\s+into|drop\\s+table|delete\\s+from|sqlmap|acunetix|nmap)"), "MEDIUM");
    }

    private final SecurityEventService securityEventService;
    private final SecurityAlertProperties securityAlertProperties;

    public SecurityAttackDetectFilter(SecurityEventService securityEventService,
                                      SecurityAlertProperties securityAlertProperties) {
        this.securityEventService = securityEventService;
        this.securityAlertProperties = securityAlertProperties;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        if (!Boolean.TRUE.equals(securityAlertProperties.getEnabled())
                || !Boolean.TRUE.equals(securityAlertProperties.getAttackDetectEnabled())) {
            return true;
        }
        String path = request.getRequestURI();
        return !StringUtils.hasText(path) || !path.startsWith("/api/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        detectAndRecord(request);
        filterChain.doFilter(request, response);
    }

    private void detectAndRecord(HttpServletRequest request) {
        String uri = request.getRequestURI();
        String query = request.getQueryString();
        String userAgent = request.getHeader("User-Agent");
        String payload = (uri == null ? "" : uri) + " " + (query == null ? "" : query) + " " + (userAgent == null ? "" : userAgent);

        for (Map.Entry<Pattern, String> entry : RISK_PATTERNS.entrySet()) {
            if (entry.getKey().matcher(payload).find()) {
                securityEventService.recordAttackProbe(
                        request.getMethod(),
                        buildUriWithQuery(uri, query),
                        resolveClientIp(request),
                        userAgent,
                        "matched pattern: " + entry.getKey().pattern(),
                        entry.getValue()
                );
                return;
            }
        }
    }

    private String buildUriWithQuery(String uri, String query) {
        if (!StringUtils.hasText(query)) {
            return uri;
        }
        return uri + "?" + query;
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
