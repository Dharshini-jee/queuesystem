package com.queue.queuesystem.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.queue.queuesystem.dto.NoticeRequest;
import com.queue.queuesystem.dto.NoticeResponse;
import com.queue.queuesystem.entity.BranchNotice;
import com.queue.queuesystem.entity.Role;
import com.queue.queuesystem.entity.User;
import com.queue.queuesystem.repository.BranchNoticeRepository;
import com.queue.queuesystem.repository.BranchRepository;
import com.queue.queuesystem.repository.UserRepository;

@Service
public class NoticeService {

    private final BranchNoticeRepository noticeRepository;
    private final BranchRepository branchRepository;
    private final UserRepository userRepository;

    public NoticeService(BranchNoticeRepository noticeRepository,
                         BranchRepository branchRepository,
                         UserRepository userRepository) {
        this.noticeRepository = noticeRepository;
        this.branchRepository = branchRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<NoticeResponse> activeNotices(Integer branchId) {
        return noticeRepository
                .findByBranchIdAndActiveTrueAndExpiresAtAfterOrderByCreatedAtDesc(
                        branchId, LocalDateTime.now())
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public NoticeResponse create(String email, Integer branchId, NoticeRequest request) {
        User user = getUser(email);
        if (!branchRepository.existsById(branchId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Branch not found");
        }
        checkBranchAccess(user, branchId);

        int hours = request.getHours() == null ? 4 : request.getHours();

        BranchNotice notice = new BranchNotice();
        notice.setBranchId(branchId);
        notice.setType(request.getType());
        notice.setMessage(request.getMessage().trim());
        notice.setCreatedBy(user.getId());
        notice.setExpiresAt(LocalDateTime.now().plusHours(hours));
        noticeRepository.save(notice);

        return toResponse(notice);
    }

    @Transactional
    public void remove(String email, Long noticeId) {
        User user = getUser(email);
        BranchNotice notice = noticeRepository.findById(noticeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Notice not found"));
        checkBranchAccess(user, notice.getBranchId());
        notice.setActive(false);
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

    private NoticeResponse toResponse(BranchNotice n) {
        return new NoticeResponse(n.getId(), n.getBranchId(), n.getType().name(),
                n.getMessage(), n.getCreatedAt(), n.getExpiresAt());
    }
}