package com.urlshortener.service;

import com.urlshortener.dto.request.CreateUrlRequest;
import com.urlshortener.dto.request.UpdateUrlRequest;
import com.urlshortener.dto.response.UrlResponse;
import com.urlshortener.dto.response.UrlStatsResponse;
import com.urlshortener.entity.Url;
import com.urlshortener.exception.UrlNotFoundException;
import com.urlshortener.repository.UrlRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor

public class UrlService {
    private final UrlRepository urlRepository;
    private static final String CHARACTERS = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int SHORT_CODE_LENGTH = 6;
    private static final SecureRandom random = new SecureRandom();
    private static final DateTimeFormatter formatter = DateTimeFormatter.ISO_DATE_TIME;

    @Transactional
    public UrlResponse createShortUrl(CreateUrlRequest request) {
        String shortCode = generateUniqueShortCode();

        Url url = new Url();
        url.setUrl(request.getUrl());
        url.setShortCode(shortCode);
        url.setAccessCount(0L);

        Url savedUrl = urlRepository.save(url);
        return mapToUrlResponse(savedUrl);
    }

    @Transactional(readOnly = true)
    public UrlResponse getUrlByShortCode(String shortCode) {
        Url url = urlRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new UrlNotFoundException("URL curta não encontrada"));
        return mapToUrlResponse(url);
    }

    @Transactional
    public UrlResponse updateUrl(String shortCode, UpdateUrlRequest request) {
        Url url = urlRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new UrlNotFoundException("URL curta não encontrada"));

        url.setUrl(request.getUrl());
        Url updatedUrl = urlRepository.save(url);

        return mapToUrlResponse(updatedUrl);
    }

    @Transactional
    public void deleteUrl(String shortCode) {
        Url url = urlRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new UrlNotFoundException("URL curta não encontrada"));
        urlRepository.delete(url);
    }

    @Transactional
    public UrlStatsResponse getUrlStats(String shortCode) {
        Url url = urlRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new UrlNotFoundException("URL curta não encontrada"));
        return mapToUrlStatsResponse(url);
    }

    @Transactional
    public void incrementAccessCount(String shortCode) {
        Url url = urlRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new UrlNotFoundException("URL curta não encontrada"));
        url.setAccessCount(url.getAccessCount() + 1);
        urlRepository.save(url);
    }

    private String generateUniqueShortCode() {
        String shortCode;
        do {
            shortCode = generateShortCode();
        } while (urlRepository.existsByShortCode(shortCode));
        return shortCode;
    }

    private String generateShortCode() {
        StringBuilder sb = new StringBuilder(SHORT_CODE_LENGTH);
        for (int i = 0; i < SHORT_CODE_LENGTH; i++) {
            int index = random.nextInt(CHARACTERS.length());
            sb.append(CHARACTERS.charAt(index));
        }
        return sb.toString();
    }

    private UrlResponse mapToUrlResponse(Url url) {
        return new UrlResponse(
                url.getId().toString(),
                url.getUrl(),
                url.getShortCode(),
                url.getCreatedAt().format(formatter),
                url.getUpdatedAt().format(formatter)
        );
    }

    private UrlStatsResponse mapToUrlStatsResponse(Url url) {
        return new UrlStatsResponse(
                url.getId().toString(),
                url.getUrl(),
                url.getShortCode(),
                url.getCreatedAt().format(formatter),
                url.getUpdatedAt().format(formatter),
                url.getAccessCount()
        );
    }
}