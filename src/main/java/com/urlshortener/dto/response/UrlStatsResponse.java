package com.urlshortener.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class UrlStatsResponse {
    private String id;
    private String url;
    private String shortUrl;
    private String createdAt;
    private String updatedAt;
    private Long acessCount;

}
