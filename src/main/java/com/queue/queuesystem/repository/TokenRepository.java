package com.queue.queuesystem.repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.queue.queuesystem.entity.Token;
import com.queue.queuesystem.entity.TokenStatus;
import java.util.Optional;

public interface TokenRepository extends JpaRepository<Token, Long> {

    @Query("select coalesce(max(t.tokenNumber), 0) from Token t "
         + "where t.service.id = :serviceId and t.tokenDate = :date")
    int findMaxTokenNumber(@Param("serviceId") Integer serviceId, @Param("date") LocalDate date);

    boolean existsByUserIdAndServiceIdAndTokenDateAndStatusIn(
            Long userId, Integer serviceId, LocalDate date, Collection<TokenStatus> statuses);

    List<Token> findByUserIdAndTokenDateOrderByIdDesc(Long userId, LocalDate date);

    @Query("select count(t) from Token t "
         + "where t.service.id = :serviceId and t.tokenDate = :date "
         + "and t.status = com.queue.queuesystem.entity.TokenStatus.WAITING "
         + "and t.tokenNumber < :number")
    long countWaitingAhead(@Param("serviceId") Integer serviceId,
                           @Param("date") LocalDate date,
                           @Param("number") Integer number);

    @Query("select t from Token t "
         + "where t.service.id = :serviceId and t.tokenDate = :date "
         + "and t.status in (com.queue.queuesystem.entity.TokenStatus.CALLED, "
         + "com.queue.queuesystem.entity.TokenStatus.SERVING) "
         + "order by t.tokenNumber desc")
    List<Token> findCurrentlyServing(@Param("serviceId") Integer serviceId,
                                     @Param("date") LocalDate date);
    Optional<Token> findFirstByServiceIdAndTokenDateAndStatusOrderByPriorityDescTokenNumberAsc(
            Integer serviceId, LocalDate date, TokenStatus status);

    List<Token> findByServiceIdAndTokenDateAndStatusOrderByPriorityDescTokenNumberAsc(
            Integer serviceId, LocalDate date, TokenStatus status);
    
    @Modifying
    @Query("update Token t set t.status = com.queue.queuesystem.entity.TokenStatus.EXPIRED "
         + "where t.status in (com.queue.queuesystem.entity.TokenStatus.WAITING, "
         + "com.queue.queuesystem.entity.TokenStatus.CALLED) and t.tokenDate < :today")
    int expireOldTokens(@Param("today") LocalDate today);
}