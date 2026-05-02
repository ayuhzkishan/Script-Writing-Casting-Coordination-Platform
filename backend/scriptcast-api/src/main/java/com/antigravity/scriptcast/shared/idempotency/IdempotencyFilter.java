package com.antigravity.scriptcast.shared.idempotency;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Set;

/**
 * Idempotency filter for POST/PATCH/DELETE requests.
 *
 * Flow:
 *  1. Read "Idempotency-Key" header.
 *  2. If key found in Redis → return cached response immediately (replay).
 *  3. Otherwise → proceed with request, cache response body under the key (TTL 24h).
 *
 * Keys are namespaced as  idempotency:{key}
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class IdempotencyFilter extends OncePerRequestFilter {

    private static final String HEADER = "Idempotency-Key";
    private static final String REDIS_PREFIX = "idempotency:";
    private static final Duration TTL = Duration.ofHours(24);
    private static final Set<String> MUTATION_METHODS =
            Set.of(HttpMethod.POST.name(), HttpMethod.PATCH.name(), HttpMethod.DELETE.name());

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {

        // Only apply to mutating HTTP methods
        if (!MUTATION_METHODS.contains(request.getMethod())) {
            chain.doFilter(request, response);
            return;
        }

        String idempotencyKey = request.getHeader(HEADER);
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            // No key → pass through (key not mandatory for all endpoints)
            chain.doFilter(request, response);
            return;
        }

        String redisKey = REDIS_PREFIX + idempotencyKey;

        // ── Cache hit → replay cached response ───────────────────────────────
        String cached = redisTemplate.opsForValue().get(redisKey);
        if (cached != null) {
            log.debug("Idempotency cache hit for key: {}", idempotencyKey);
            IdempotencyCacheEntry entry = objectMapper.readValue(cached, IdempotencyCacheEntry.class);
            response.setStatus(entry.status());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            response.getWriter().write(entry.body());
            return;
        }

        // ── Cache miss → execute request and cache result ─────────────────────
        ContentCachingResponseWrapper wrappedResponse = new ContentCachingResponseWrapper(response);
        try {
            chain.doFilter(request, wrappedResponse);
        } finally {
            // Only cache successful (2xx) responses
            int status = wrappedResponse.getStatus();
            if (status >= 200 && status < 300) {
                String responseBody = new String(
                        wrappedResponse.getContentAsByteArray(), StandardCharsets.UTF_8);
                IdempotencyCacheEntry entry = new IdempotencyCacheEntry(status, responseBody);
                redisTemplate.opsForValue().set(
                        redisKey, objectMapper.writeValueAsString(entry), TTL);
                log.debug("Idempotency response cached for key: {} (status={})", idempotencyKey, status);
            }
            wrappedResponse.copyBodyToResponse();
        }
    }

    /** Simple record stored in Redis as JSON. */
    public record IdempotencyCacheEntry(int status, String body) {}
}
