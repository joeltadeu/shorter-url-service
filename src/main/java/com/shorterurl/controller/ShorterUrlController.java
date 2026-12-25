package com.shorterurl.controller;

import com.shorterurl.domain.ShorterUrl;
import com.shorterurl.dto.ShorterUrlRequest;
import com.shorterurl.dto.ShorterUrlResponse;
import com.shorterurl.service.ShorterUrlService;
import com.shorterurl.service.exception.handler.StandardError;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.net.URI;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.view.RedirectView;

/**
 * REST endpoints to shorten a URL and to open a short link.
 *
 * <p>Errors are turned into responses by {@link
 * com.shorterurl.service.exception.handler.ResourceExceptionHandler}.
 */
@RestController
@RequestMapping("/v1/urls")
@Tag(name = "Shorter URL", description = "Operations for generating and resolving shortened URLs")
public class ShorterUrlController {

  private static final Logger LOGGER = LoggerFactory.getLogger(ShorterUrlController.class);

  private final ShorterUrlService service;

  public ShorterUrlController(ShorterUrlService service) {
    this.service = service;
  }

  /**
   * Shortens a URL.
   *
   * @param request the URL to shorten
   * @param httpRequest used to build the short link from the address the client called
   * @return 201 with the short link in the body and in the Location header
   */
  @Operation(
      summary = "Shorten a URL",
      description =
          "Accepts an http or https URL and returns a short link that works for 365 days. "
              + "Sending the same URL again returns the same ID and renews its expiry.")
  @ApiResponses({
    @ApiResponse(
        responseCode = "201",
        description = "Shortened URL created successfully",
        headers =
            @Header(
                name = "Location",
                description = "Redirect URL of the created shortened resource",
                schema = @Schema(type = "string", example = "http://localhost:8081/v1/urls/32D5LUk")),
        content =
            @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = ShorterUrlResponse.class))),
    @ApiResponse(
        responseCode = "400",
        description = "The URL is missing, invalid, or not http/https",
        content =
            @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = StandardError.class)))
  })
  @PostMapping(
      consumes = MediaType.APPLICATION_JSON_VALUE,
      produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<ShorterUrlResponse> shorter(
      @RequestBody(
              description = "Payload containing the original URL to be shortened",
              required = true,
              content = @Content(schema = @Schema(implementation = ShorterUrlRequest.class)))
          @org.springframework.web.bind.annotation.RequestBody
          @Valid
          ShorterUrlRequest request,
      HttpServletRequest httpRequest) {
    LOGGER.info("Received url to shorten: {}", request.url());

    ShorterUrl saved = service.shorterUrl(request.url());

    URI location = URI.create(httpRequest.getRequestURL().toString() + "/" + saved.getId());
    ShorterUrlResponse response =
        new ShorterUrlResponse(
            saved.getId(), saved.getUrl(), location.toString(), saved.getExpiredAt());

    LOGGER.info("Shortened url created: {}", location);
    return ResponseEntity.created(location).body(response);
  }

  /**
   * Redirects a short link to its original URL.
   *
   * @param id the ID of the short link
   * @return a 302 redirect to the original URL
   */
  @Operation(
      summary = "Redirect to original URL",
      description =
          "Looks up the ID and answers with an HTTP 302 redirect to the original URL. "
              + "Swagger UI and Scalar follow the redirect, so open the link in a browser to try it.")
  @ApiResponses({
    @ApiResponse(
        responseCode = "302",
        description = "Redirect to the original URL",
        headers =
            @Header(
                name = "Location",
                description = "The original URL",
                schema =
                    @Schema(
                        type = "string",
                        example = "https://www.youtube.com/watch?v=MarSC2dFA9g")),
        content = @Content),
    @ApiResponse(
        responseCode = "404",
        description = "The ID is unknown or has expired",
        content =
            @Content(
                mediaType = MediaType.APPLICATION_JSON_VALUE,
                schema = @Schema(implementation = StandardError.class)))
  })
  @GetMapping("/{id}")
  public RedirectView redirect(
      @Parameter(
              description = "The hash ID of the shortened URL",
              example = "32D5LUk",
              required = true)
          @PathVariable
          String id) {
    LOGGER.info("Shortened url to redirect: {}", id);
    String originalUrl = service.getOriginalURL(id);
    LOGGER.info("Original URL: {}", originalUrl);
    RedirectView redirectView = new RedirectView();
    redirectView.setUrl(originalUrl);
    return redirectView;
  }
}
