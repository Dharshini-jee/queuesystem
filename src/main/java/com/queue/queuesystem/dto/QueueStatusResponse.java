package com.queue.queuesystem.dto;

public class QueueStatusResponse {

    private Long tokenId;
    private String tokenCode;
    private String status;
    private long peopleAhead;
    private long position;
    private long estimatedWaitMinutes;
    private String nowServing;

    public QueueStatusResponse(Long tokenId, String tokenCode, String status,
                               long peopleAhead, long position,
                               long estimatedWaitMinutes, String nowServing) {
        this.tokenId = tokenId;
        this.tokenCode = tokenCode;
        this.status = status;
        this.peopleAhead = peopleAhead;
        this.position = position;
        this.estimatedWaitMinutes = estimatedWaitMinutes;
        this.nowServing = nowServing;
    }

    public Long getTokenId() { return tokenId; }
    public String getTokenCode() { return tokenCode; }
    public String getStatus() { return status; }
    public long getPeopleAhead() { return peopleAhead; }
    public long getPosition() { return position; }
    public long getEstimatedWaitMinutes() { return estimatedWaitMinutes; }
    public String getNowServing() { return nowServing; }
}