package com.shorterurl.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

/**
 * Body of the response after a URL is shortened.
 *
 * @param id the ID of the short link
 * @param originalUrl the URL the link opens
 * @param shortenedUrl the full short link
 * @param expiresAt when the link stops working
 */
@Schema(description = "Response payload returned after a URL is shortened")
public record ShorterUrlResponse(
    @Schema(description = "The hash ID that identifies the shortened URL", example = "32D5LUk")
        String id,
    @Schema(
            description = "The original long URL",
            example = "https://www.youtube.com/watch?v=MarSC2dFA9g")
        String originalUrl,
    @Schema(
            description = "The ready-to-use shortened URL",
            example = "http://localhost:8081/v1/urls/32D5LUk")
        String shortenedUrl,
    @Schema(
            description = "Date and time when the shortened URL expires",
            format = "yyyy-MM-dd HH:mm:ss", example = "2027-12-25 14:30:00")
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        LocalDateTime expiresAt) {}
