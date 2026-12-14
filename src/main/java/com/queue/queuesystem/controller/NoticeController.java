package com.queue.queuesystem.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.queue.queuesystem.dto.NoticeRequest;
import com.queue.queuesystem.dto.NoticeResponse;
import com.queue.queuesystem.service.NoticeService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class NoticeController {

    private final NoticeService noticeService;

    public NoticeController(NoticeService noticeService) {
        this.noticeService = noticeService;
    }

    // Public: anyone can read a branch's current notices, before login or booking
    @GetMapping("/branches/{branchId}/notices")
    public List<NoticeResponse> notices(@PathVariable Integer branchId) {
        return noticeService.activeNotices(branchId);
    }

    @PostMapping("/staff/branches/{branchId}/notices")
    @PreAuthorize("hasAnyRole('STAFF','ADMIN')")
    public ResponseEntity<NoticeResponse> create(@PathVariable Integer branchId,
                                                 @Valid @RequestBody NoticeRequest request,
                                                 Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(noticeService.create(auth.getName(), branchId, request));
    }

    @DeleteMapping("/staff/notices/{id}")
    @PreAuthorize("hasAnyRole('STAFF','ADMIN')")
    public ResponseEntity<Void> remove(@PathVariable Long id, Authentication auth) {
        noticeService.remove(auth.getName(), id);
        return ResponseEntity.noContent().build();
    }
}