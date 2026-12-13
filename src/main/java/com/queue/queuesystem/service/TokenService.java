package com.queue.queuesystem.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.queue.queuesystem.dto.QueueStatusResponse;
import com.queue.queuesystem.dto.TokenResponse;
import com.queue.queuesystem.entity.Role;
import com.queue.queuesystem.entity.ServiceItem;
import com.queue.queuesystem.entity.Token;
import com.queue.queuesystem.entity.TokenStatus;
import com.queue.queuesystem.entity.User;
import com.queue.queuesystem.repository.ServiceItemRepository;
import com.queue.queuesystem.repository.TokenRepository;
import com.queue.queuesystem.repository.UserRepository;

@Service
public class TokenService {

    private static final List<TokenStatus> ACTIVE =
            List.of(TokenStatus.WAITING, TokenStatus.CALLED, TokenStatus.SERVING);

    private final TokenRepository tokenRepository;
    private final ServiceItemRepository serviceItemRepository;
    private final UserRepository userRepository;

    public TokenService(TokenRepository tokenRepository,
                        ServiceItemRepository serviceItemRepository,
                        UserRepository userRepository) {
        this.tokenRepository = tokenRepository;
        this.serviceItemRepository = serviceItemRepository;
        this.userRepository = userRepository;
    }

    // ---------------- Customer actions ----------------

    @Transactional
    public TokenResponse book(String email, Integer serviceId) {
        User user = getUser(email);

        // Locks this service row until the transaction ends,
        // so two people cannot get the same token number.
        ServiceItem service = serviceItemRepository.findByIdForUpdate(serviceId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Service not found"));

        LocalDate today = LocalDate.now();

        if (tokenRepository.existsByUserIdAndServiceIdAndTokenDateAndStatusIn(
                user.getId(), serviceId, today, ACTIVE)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "You already have an active token for this service today");
        }

        int next = tokenRepository.findMaxTokenNumber(serviceId, today) + 1;

        Token token = new Token();
        token.setUserId(user.getId());
        token.setBranchId(service.getBranch().getId());
        token.setService(service);
        token.setTokenDate(today);
        token.setTokenNumber(next);
        token.setStatus(TokenStatus.WAITING);
        tokenRepository.save(token);

        return toResponse(token);
    }

    @Transactional(readOnly = true)
    public List<TokenResponse> myTokens(String email) {
        User user = getUser(email);
        return tokenRepository.findByUserIdAndTokenDateOrderByIdDesc(user.getId(), LocalDate.now())
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public QueueStatusResponse status(String email, Long tokenId) {
        User user = getUser(email);

        Token token = tokenRepository.findById(tokenId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Token not found"));

        if (!token.getUserId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This is not your token");
        }

        ServiceItem service = token.getService();
        String code = String.format("%s-%03d", service.getTokenPrefix(), token.getTokenNumber());

        long ahead = 0;
        long wait = 0;
        if (token.getStatus() == TokenStatus.WAITING) {
            ahead = tokenRepository.countWaitingAhead(
                    service.getId(), token.getTokenDate(), token.getTokenNumber());
            wait = ahead * service.getAvgServiceMinutes();
        }

        String nowServing = "None";
        List<Token> serving = tokenRepository.findCurrentlyServing(service.getId(), token.getTokenDate());
        if (!serving.isEmpty()) {
            nowServing = String.format("%s-%03d", service.getTokenPrefix(), serving.get(0).getTokenNumber());
        }

        return new QueueStatusResponse(token.getId(), code, token.getStatus().name(),
                ahead, ahead + 1, wait, nowServing);
    }

    @Transactional
    public TokenResponse cancel(String email, Long tokenId) {
        User user = getUser(email);

        Token token = tokenRepository.findById(tokenId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Token not found"));

        if (!token.getUserId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This is not your token");
        }
        if (token.getStatus() != TokenStatus.WAITING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Only a waiting token can be cancelled");
        }

        token.setStatus(TokenStatus.CANCELLED);
        token.setCompletedAt(LocalDateTime.now());
        return toResponse(token);
    }

    // ---------------- Staff actions ----------------

    @Transactional
    public TokenResponse callNext(String email, Integer serviceId) {
        User staff = getUser(email);

        ServiceItem service = serviceItemRepository.findByIdForUpdate(serviceId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Service not found"));
        checkBranchAccess(staff, service.getBranch().getId());

        LocalDate today = LocalDate.now();

        if (!tokenRepository.findCurrentlyServing(serviceId, today).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Complete or skip the current token first");
        }

        Token next = tokenRepository
                .findFirstByServiceIdAndTokenDateAndStatusOrderByPriorityDescTokenNumberAsc(
                        serviceId, today, TokenStatus.WAITING)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No tokens waiting"));

        next.setStatus(TokenStatus.CALLED);
        next.setCalledAt(LocalDateTime.now());
        return toResponse(next);
    }

    @Transactional
    public TokenResponse complete(String email, Long tokenId) {
        Token token = loadForStaff(email, tokenId);
        if (token.getStatus() != TokenStatus.CALLED && token.getStatus() != TokenStatus.SERVING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Token is not being served");
        }
        token.setStatus(TokenStatus.COMPLETED);
        token.setCompletedAt(LocalDateTime.now());
        return toResponse(token);
    }

    @Transactional
    public TokenResponse skip(String email, Long tokenId) {
        Token token = loadForStaff(email, tokenId);
        if (token.getStatus() != TokenStatus.CALLED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Only a called token can be skipped");
        }
        token.setStatus(TokenStatus.EXPIRED);
        token.setCompletedAt(LocalDateTime.now());
        return toResponse(token);
    }

    @Transactional(readOnly = true)
    public List<TokenResponse> waitingList(String email, Integer serviceId) {
        User staff = getUser(email);
        ServiceItem service = serviceItemRepository.findById(serviceId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Service not found"));
        checkBranchAccess(staff, service.getBranch().getId());
        return tokenRepository
                .findByServiceIdAndTokenDateAndStatusOrderByPriorityDescTokenNumberAsc(
                        serviceId, LocalDate.now(), TokenStatus.WAITING)
                .stream().map(this::toResponse).toList();
    }

    // ---------------- Helpers ----------------

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
    }

    private Token loadForStaff(String email, Long tokenId) {
        User staff = getUser(email);
        Token token = tokenRepository.findById(tokenId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Token not found"));
        checkBranchAccess(staff, token.getBranchId());
        return token;
    }

    private void checkBranchAccess(User staff, Integer branchId) {
        if (staff.getRole() == Role.ADMIN) {
            return;
        }
        if (staff.getBranchId() == null || !staff.getBranchId().equals(branchId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This token belongs to another branch");
        }
    }

    private TokenResponse toResponse(Token t) {
        ServiceItem s = t.getService();
        String code = String.format("%s-%03d", s.getTokenPrefix(), t.getTokenNumber());
        return new TokenResponse(t.getId(), code, t.getTokenNumber(), s.getName(),
                s.getBranch().getName(), t.getTokenDate(), t.getStatus().name());
    }
}