package com.queue.queuesystem.dto;

import com.queue.queuesystem.entity.NoticeType;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class NoticeRequest {

    @NotNull(message = "type is required")
    private NoticeType type;

    @NotBlank(message = "message is required")
    @Size(max = 255, message = "message is too long")
    private String message;

    @Min(1)
    @Max(24)
    private Integer hours;

    public NoticeType getType() { return type; }
    public void setType(NoticeType type) { this.type = type; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public Integer getHours() { return hours; }
    public void setHours(Integer hours) { this.hours = hours; }
}