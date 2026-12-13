package com.queue.queuesystem.dto;
import jakarta.validation.constraints.NotNull;
public class BookTokenRequest {
	@NotNull(message = "serviceId is required")
    private Integer serviceId;

    public Integer getServiceId() { return serviceId; }
    public void setServiceId(Integer serviceId) { this.serviceId = serviceId; }

	

}
