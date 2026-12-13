package com.queue.queuesystem.controller;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.queue.queuesystem.dto.TokenResponse;
import com.queue.queuesystem.service.TokenService;

@RestController
@RequestMapping("/api/staff")
@PreAuthorize("hasAnyRole('STAFF','ADMIN')")
public class StaffController {

    private final TokenService tokenService;

    public StaffController(TokenService tokenService) {
        this.tokenService = tokenService;
    }

    @GetMapping("/services/{serviceId}/waiting")
    public List<TokenResponse> waiting(@PathVariable Integer serviceId, Authentication auth) {
        return tokenService.waitingList(auth.getName(), serviceId);
    }

    @PostMapping("/services/{serviceId}/call-next")
    public TokenResponse callNext(@PathVariable Integer serviceId, Authentication auth) {
        return tokenService.callNext(auth.getName(), serviceId);
    }

    @PostMapping("/tokens/{id}/complete")
    public TokenResponse complete(@PathVariable Long id, Authentication auth) {
        return tokenService.complete(auth.getName(), id);
    }

    @PostMapping("/tokens/{id}/skip")
    public TokenResponse skip(@PathVariable Long id, Authentication auth) {
        return tokenService.skip(auth.getName(), id);
    }
}