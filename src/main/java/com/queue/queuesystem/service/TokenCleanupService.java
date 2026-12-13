package com.queue.queuesystem.service;

import java.time.LocalDate;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.queue.queuesystem.repository.TokenRepository;

@Service
public class TokenCleanupService {

    private final TokenRepository tokenRepository;

    public TokenCleanupService(TokenRepository tokenRepository) {
        this.tokenRepository = tokenRepository;
    }

    // Runs every day at 00:05. Tokens from earlier days that were never served are expired.
    @Scheduled(cron = "0 5 0 * * *")
    @Transactional
    public void expireOldTokens() {
        int count = tokenRepository.expireOldTokens(LocalDate.now());
        System.out.println("Expired old tokens: " + count);
    }
}