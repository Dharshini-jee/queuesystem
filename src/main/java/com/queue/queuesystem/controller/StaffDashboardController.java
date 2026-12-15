package com.queue.queuesystem.controller;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.queue.queuesystem.dto.BranchOption;
import com.queue.queuesystem.dto.TokenResponse;
import com.queue.queuesystem.service.StaffQueueService;

@RestController
@RequestMapping("/api/staff")
@PreAuthorize("hasAnyRole('STAFF','ADMIN')")
public class StaffDashboardController {

    private final StaffQueueService staffQueueService;

    public StaffDashboardController(StaffQueueService staffQueueService) {
        this.staffQueueService = staffQueueService;
    }

    @GetMapping("/branches")
    public List<BranchOption> branches(Authentication auth) {
        return staffQueueService.branchesFor(auth.getName());
    }

    @GetMapping("/services/{serviceId}/current")
    public List<TokenResponse> current(@PathVariable Integer serviceId, Authentication auth) {
        return staffQueueService.currentTokens(auth.getName(), serviceId);
    }
}