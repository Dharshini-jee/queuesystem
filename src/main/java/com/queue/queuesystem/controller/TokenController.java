package com.queue.queuesystem.controller;
import java.util.List;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.queue.queuesystem.dto.BookTokenRequest;
import com.queue.queuesystem.dto.TokenResponse;
import com.queue.queuesystem.service.TokenService;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PathVariable;
import com.queue.queuesystem.dto.QueueStatusResponse;
import org.springframework.web.bind.annotation.DeleteMapping;
@RestController
@RequestMapping("/api/tokens")

public class TokenController {
	private final TokenService tokenService;

    public TokenController(TokenService tokenService) {
        this.tokenService = tokenService;
    }

    @PostMapping
    public ResponseEntity<TokenResponse> book(@Valid @RequestBody BookTokenRequest request,
                                              Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(tokenService.book(auth.getName(), request.getServiceId()));
    }

    @GetMapping("/my")
    public List<TokenResponse> myTokens(Authentication auth) {
        return tokenService.myTokens(auth.getName());
    }
    @GetMapping("/{id}/status")
    public QueueStatusResponse status(@PathVariable Long id, Authentication auth) {
        return tokenService.status(auth.getName(), id);
    }
    @DeleteMapping("/{id}")
    public TokenResponse cancel(@PathVariable Long id, Authentication auth) {
        return tokenService.cancel(auth.getName(), id);
    }


}
