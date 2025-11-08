package com.tejas.url_shortner.service;

import com.tejas.url_shortner.dto.ShortUrlDto;
import com.tejas.url_shortner.id.SnowflakeIdGenerator;
import com.tejas.url_shortner.model.ShortUrl;
import com.tejas.url_shortner.repository.ShortUrlRepository;
import com.tejas.url_shortner.util.Base32;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;

/**
 * Snowflake-backed ShortUrlService implementation.
 * <p>
 * Approach:
 * - Generate a distributed unique 64-bit id locally via SnowflakeIdGenerator.
 * - Encode the numeric id into a compact, URL-friendly code using Base32
 * (you can substitute Base62/Base64 if desired).
 * - Persist mapping in the backing repository with the generated code as key.
 * <p>
 * Advantages:
 * - No central DB auto-increment bottleneck: ids are created locally per node.
 * - Monotonic / time-ordered ids (encodes timestamp), useful for sorting.
 * <p>
 * Notes:
 * - Ensure unique machineId per node (configured) to avoid id collisions.
 * - This implementation still persists to DB for durability and supports idempotency check
 * via originalUrl lookup (optional).
 */
@Service
@Qualifier("snowflakeShortUrlService")
public class SnowflakeShortUrlService implements ShortUrlService {
    private static final Logger log = LoggerFactory.getLogger(SnowflakeShortUrlService.class);

    private final ShortUrlRepository repository;
    private final SnowflakeIdGenerator idGenerator;
    private final String baseHost;


    public SnowflakeShortUrlService(ShortUrlRepository repository,
                                    SnowflakeIdGenerator idGenerator,
                                    @Value("${app.base-url:http://localhost:8080}") String baseHost) {
        this.repository = repository;
        this.idGenerator = idGenerator;
        this.baseHost = baseHost.endsWith("/") ? baseHost.substring(0, baseHost.length() - 1) : baseHost;
    }

    @Override
    @Transactional
    public ShortUrlDto create(String originalUrl, String customAlias, Integer expiryDays) {
        if (originalUrl == null || originalUrl.isBlank()) throw new IllegalArgumentException("originalUrl required");
        String normalized = originalUrl.trim();

// expiry handling
        Instant expiresAt = null;
        if (expiryDays != null && expiryDays > 0) {
            expiresAt = Instant.now().plusSeconds((long) expiryDays * 86400L);
        }

// custom alias path
        if (customAlias != null && !customAlias.isBlank()) {
            if (repository.existsByCode(customAlias)) {
                throw new IllegalArgumentException("custom alias already taken");
            }
            ShortUrl entity = new ShortUrl(normalized, Instant.now(), expiresAt);
            entity.setCode(customAlias);
            ShortUrl saved = repository.save(entity);
            return buildResponse(saved);
        }

// idempotency: return existing if same originalUrl exists
        Optional<ShortUrl> existing = repository.findByOriginalUrl(normalized);
        if (existing.isPresent()) {
            ShortUrl e = existing.get();
            if (e.getExpiresAt() == null || e.getExpiresAt().isAfter(Instant.now())) {
                return buildResponse(e);
            }
        }

// generate distributed id
        long id = idGenerator.nextId();

// encode to Base32 for compact, case-insensitive URL code
        String code = Base32.encode(id);

// persist mapping
        ShortUrl entity = new ShortUrl(normalized, Instant.now(), expiresAt);
        entity.setCode(code);
        ShortUrl saved = repository.save(entity);
        return buildResponse(saved);
    }


    private ShortUrlDto buildResponse(ShortUrl e) {
        String shortUrl = baseHost + "/" + e.getCode();
        return new ShortUrlDto(e.getCode(), shortUrl, e.getOriginalUrl(), e.getCreatedAt());
    }
}
