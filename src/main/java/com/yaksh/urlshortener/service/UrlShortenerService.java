package com.yaksh.urlshortener.service;

import com.yaksh.urlshortener.dto.AnalyticsResponse;
import com.yaksh.urlshortener.dto.CreateUrlRequest;
import com.yaksh.urlshortener.dto.UrlResponse;
import com.yaksh.urlshortener.entity.UrlMapping;
import com.yaksh.urlshortener.exception.ResourceNotFoundException;
import com.yaksh.urlshortener.repository.UrlMappingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.Random;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class UrlShortenerService {

    private final UrlMappingRepository repository;
    private final StringRedisTemplate redisTemplate;

    @Value("${app.base-url}")
    private String baseUrl;

    private static final String CHARACTERS =
            "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

    private static final int CODE_LENGTH = 7;

    public UrlResponse createShortUrl(CreateUrlRequest request) {
        String normalizedUrl = normalizeUrl(request.getOriginalUrl());
        validateUrl(normalizedUrl);

        String shortCode;

        if (request.getCustomAlias() != null && !request.getCustomAlias().isBlank()) {
            shortCode = request.getCustomAlias().trim();

            if (repository.existsByShortCode(shortCode)) {
                throw new IllegalArgumentException("Custom alias already exists");
            }
        } else {
            shortCode = generateUniqueShortCode();
        }

        UrlMapping mapping = UrlMapping.builder()
                .originalUrl(normalizedUrl)
                .shortCode(shortCode)
                .customAlias(request.getCustomAlias())
                .clickCount(0L)
                .expiresAt(request.getExpiresAt())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        UrlMapping saved = repository.save(mapping);

        redisTemplate.opsForValue().set(
                "url:" + saved.getShortCode(),
                saved.getOriginalUrl(),
                24,
                TimeUnit.HOURS
        );

        return toResponse(saved);
    }

    public String getOriginalUrlAndTrackClick(String shortCode) {
        String cacheKey = "url:" + shortCode;

        String cachedUrl = redisTemplate.opsForValue().get(cacheKey);

        UrlMapping mapping = repository.findByShortCode(shortCode)
                .orElseThrow(() -> new ResourceNotFoundException("Short URL not found"));

        if (mapping.getExpiresAt() != null && mapping.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Short URL has expired");
        }

        mapping.setClickCount(mapping.getClickCount() + 1);
        mapping.setUpdatedAt(LocalDateTime.now());
        repository.save(mapping);

        if (cachedUrl != null) {
            return cachedUrl;
        }

        redisTemplate.opsForValue().set(
                cacheKey,
                mapping.getOriginalUrl(),
                24,
                TimeUnit.HOURS
        );

        return mapping.getOriginalUrl();
    }

    public UrlResponse getUrlDetails(String shortCode) {
        UrlMapping mapping = repository.findByShortCode(shortCode)
                .orElseThrow(() -> new ResourceNotFoundException("Short URL not found"));

        return toResponse(mapping);
    }

    public AnalyticsResponse getAnalytics(String shortCode) {
        UrlMapping mapping = repository.findByShortCode(shortCode)
                .orElseThrow(() -> new ResourceNotFoundException("Short URL not found"));

        return AnalyticsResponse.builder()
                .shortCode(mapping.getShortCode())
                .originalUrl(mapping.getOriginalUrl())
                .clickCount(mapping.getClickCount())
                .createdAt(mapping.getCreatedAt())
                .expiresAt(mapping.getExpiresAt())
                .build();
    }

    private String generateUniqueShortCode() {
        String code;

        do {
            code = generateRandomCode();
        } while (repository.existsByShortCode(code));

        return code;
    }

    private String generateRandomCode() {
        Random random = new Random();
        StringBuilder builder = new StringBuilder();

        for (int i = 0; i < CODE_LENGTH; i++) {
            int index = random.nextInt(CHARACTERS.length());
            builder.append(CHARACTERS.charAt(index));
        }

        return builder.toString();
    }

    private void validateUrl(String url) {
        try {
            URI uri = URI.create(url);

            if (uri.getScheme() == null ||
                    (!uri.getScheme().equals("http") && !uri.getScheme().equals("https"))) {
                throw new IllegalArgumentException("URL must start with http:// or https://");
            }
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid URL");
        }
    }

    private String normalizeUrl(String url) {
    String trimmedUrl = url.trim();

    if (!trimmedUrl.startsWith("http://") && !trimmedUrl.startsWith("https://")) {
        return "https://" + trimmedUrl;
    }

    return trimmedUrl;
}

    private UrlResponse toResponse(UrlMapping mapping) {
        return UrlResponse.builder()
                .id(mapping.getId())
                .originalUrl(mapping.getOriginalUrl())
                .shortCode(mapping.getShortCode())
                .shortUrl(baseUrl + "/" + mapping.getShortCode())
                .clickCount(mapping.getClickCount())
                .expiresAt(mapping.getExpiresAt())
                .createdAt(mapping.getCreatedAt())
                .build();
    }
}