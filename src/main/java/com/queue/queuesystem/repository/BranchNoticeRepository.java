package com.queue.queuesystem.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.queue.queuesystem.entity.BranchNotice;

public interface BranchNoticeRepository extends JpaRepository<BranchNotice, Long> {

    List<BranchNotice> findByBranchIdAndActiveTrueAndExpiresAtAfterOrderByCreatedAtDesc(
            Integer branchId, LocalDateTime now);
}