package com.urlshortener.dto.response;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class UrlResponse {
    private String id;
    private String url;
    private String shortCode;
    private String createdAt;
    private String updatedAt;
}
