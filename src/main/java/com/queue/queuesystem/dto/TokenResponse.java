package com.queue.queuesystem.dto;
import java.time.LocalDate;
public class TokenResponse {
	private Long id;
    private String tokenCode;
    private Integer tokenNumber;
    private String serviceName;
    private String branchName;
    private LocalDate tokenDate;
    private String status;

    public TokenResponse(Long id, String tokenCode, Integer tokenNumber, String serviceName,
                         String branchName, LocalDate tokenDate, String status) {
        this.id = id;
        this.tokenCode = tokenCode;
        this.tokenNumber = tokenNumber;
        this.serviceName = serviceName;
        this.branchName = branchName;
        this.tokenDate = tokenDate;
        this.status = status;
    }

    public Long getId() { return id; }
    public String getTokenCode() { return tokenCode; }
    public Integer getTokenNumber() { return tokenNumber; }
    public String getServiceName() { return serviceName; }
    public String getBranchName() { return branchName; }
    public LocalDate getTokenDate() { return tokenDate; }
    public String getStatus() { return status; }


}
