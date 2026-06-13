package com.yaksh.urlshortener.controller;

import com.yaksh.urlshortener.dto.AnalyticsResponse;
import com.yaksh.urlshortener.dto.CreateUrlRequest;
import com.yaksh.urlshortener.dto.UrlResponse;
import com.yaksh.urlshortener.service.UrlShortenerService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@RequiredArgsConstructor
public class UrlController {

    private final UrlShortenerService service;

    @PostMapping("/api/urls")
    @ResponseStatus(HttpStatus.CREATED)
    public UrlResponse createShortUrl(@Valid @RequestBody CreateUrlRequest request) {
        return service.createShortUrl(request);
    }

    @GetMapping("/api/urls/{shortCode}")
    public UrlResponse getUrlDetails(@PathVariable String shortCode) {
        return service.getUrlDetails(shortCode);
    }

    @GetMapping("/api/urls/{shortCode}/analytics")
    public AnalyticsResponse getAnalytics(@PathVariable String shortCode) {
        return service.getAnalytics(shortCode);
    }

    @GetMapping("/{shortCode:[a-zA-Z0-9]+}")
    public void redirect(@PathVariable String shortCode, HttpServletResponse response)
            throws IOException {
        String originalUrl = service.getOriginalUrlAndTrackClick(shortCode);
        response.sendRedirect(originalUrl);
    }
}