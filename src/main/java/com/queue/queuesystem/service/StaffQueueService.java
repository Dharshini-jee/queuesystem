package com.queue.queuesystem.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.queue.queuesystem.dto.BranchOption;
import com.queue.queuesystem.dto.TokenResponse;
import com.queue.queuesystem.entity.Branch;
import com.queue.queuesystem.entity.Role;
import com.queue.queuesystem.entity.ServiceItem;
import com.queue.queuesystem.entity.Token;
import com.queue.queuesystem.entity.User;
import com.queue.queuesystem.repository.BranchRepository;
import com.queue.queuesystem.repository.ServiceItemRepository;
import com.queue.queuesystem.repository.TokenRepository;
import com.queue.queuesystem.repository.UserRepository;

@Service
public class StaffQueueService {

    private final TokenRepository tokenRepository;
    private final ServiceItemRepository serviceItemRepository;
    private final BranchRepository branchRepository;
    private final UserRepository userRepository;

    public StaffQueueService(TokenRepository tokenRepository,
                             ServiceItemRepository serviceItemRepository,
                             BranchRepository branchRepository,
                             UserRepository userRepository) {
        this.tokenRepository = tokenRepository;
        this.serviceItemRepository = serviceItemRepository;
        this.branchRepository = branchRepository;
        this.userRepository = userRepository;
    }

    // Admin sees every active branch. Staff see only their own branch.
    @Transactional(readOnly = true)
    public List<BranchOption> branchesFor(String email) {
        User user = getUser(email);
        return branchRepository.findAll().stream()
                .filter(Branch::isActive)
                .filter(b -> user.getRole() == Role.ADMIN
                        || (user.getBranchId() != null && user.getBranchId().equals(b.getId())))
                .map(b -> new BranchOption(b.getId(), b.getName(), b.getCategory().getName()))
                .toList();
    }

    // Tokens that are called or being served right now for one service
    @Transactional(readOnly = true)
    public List<TokenResponse> currentTokens(String email, Integer serviceId) {
        User user = getUser(email);
        ServiceItem service = serviceItemRepository.findById(serviceId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Service not found"));
        checkBranchAccess(user, service.getBranch().getId());

        return tokenRepository.findCurrentlyServing(serviceId, LocalDate.now())
                .stream().map(this::toResponse).toList();
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
    }

    private void checkBranchAccess(User user, Integer branchId) {
        if (user.getRole() == Role.ADMIN) {
            return;
        }
        if (user.getBranchId() == null || !user.getBranchId().equals(branchId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This is not your branch");
        }
    }

    private TokenResponse toResponse(Token t) {
        ServiceItem s = t.getService();
        String code = String.format("%s-%03d", s.getTokenPrefix(), t.getTokenNumber());
        return new TokenResponse(t.getId(), code, t.getTokenNumber(), s.getName(),
                s.getBranch().getName(), t.getTokenDate(), t.getStatus().name());
    }
}
