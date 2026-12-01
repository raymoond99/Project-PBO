package com.eventify.eventify.repository;

import com.eventify.eventify.entity.TicketInstance;
import com.eventify.eventify.enums.TicketStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TicketInstanceRepository
        extends JpaRepository<TicketInstance, Long> {

    Optional<TicketInstance> findByTicketCode(String ticketCode);

    List<TicketInstance> findByBookingId(Long bookingId);

    List<TicketInstance> findByStatus(TicketStatus status);

    boolean existsByTicketCode(String ticketCode);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM TicketInstance t WHERE t.ticketCode = :ticketCode")
    Optional<TicketInstance> findByTicketCodeWithLock(
            @Param("ticketCode") String ticketCode
    );
}