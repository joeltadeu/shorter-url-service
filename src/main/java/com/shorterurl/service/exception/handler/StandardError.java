package com.shorterurl.service.exception.handler;

import com.fasterxml.jackson.annotation.JsonFormat;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/** Body of every error response from this API. */
@Schema(description = "Error returned when a request fails")
public class StandardError implements Serializable {

  @Serial private static final long serialVersionUID = 2034300392942878889L;

  @Schema(description = "HTTP status code", example = "404")
  private Integer status;

  @Schema(description = "What went wrong", example = "URL not found for {id: 32D5LUk}")
  private String msg;

  @Schema(description = "When the error happened", format = "yyyy-MM-dd HH:mm:ss", example = "2026-12-25 14:30:00")
  @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
  private LocalDateTime timestamp;

  public StandardError(Integer status, String msg, LocalDateTime timestamp) {
    super();
    this.status = status;
    this.msg = msg;
    this.timestamp = timestamp;
  }

  public Integer getStatus() {
    return status;
  }

  public void setStatus(Integer status) {
    this.status = status;
  }

  public String getMsg() {
    return msg;
  }

  public void setMsg(String msg) {
    this.msg = msg;
  }

  public LocalDateTime getTimestamp() {
    return timestamp;
  }

  public void setTimestamp(LocalDateTime timestamp) {
    this.timestamp = timestamp;
  }
}
