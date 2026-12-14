package com.queue.queuesystem.dto;

import java.time.LocalDateTime;

public class NoticeResponse {

    private Long id;
    private Integer branchId;
    private String type;
    private String message;
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;

    public NoticeResponse(Long id, Integer branchId, String type, String message,
                          LocalDateTime createdAt, LocalDateTime expiresAt) {
        this.id = id;
        this.branchId = branchId;
        this.type = type;
        this.message = message;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
    }

    public Long getId() { return id; }
    public Integer getBranchId() { return branchId; }
    public String getType() { return type; }
    public String getMessage() { return message; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getExpiresAt() { return expiresAt; }
}