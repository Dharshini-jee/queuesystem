package com.queue.queuesystem.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.queue.queuesystem.entity.ServiceItem;

import jakarta.persistence.LockModeType;

public interface ServiceItemRepository extends JpaRepository<ServiceItem, Integer> {

    List<ServiceItem> findByBranchId(Integer branchId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from ServiceItem s where s.id = :id")
    Optional<ServiceItem> findByIdForUpdate(@Param("id") Integer id);
}