package com.eventify.eventify.entity;

import com.eventify.eventify.enums.TicketStatus;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class TicketInstance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String ticketCode;

    @Enumerated(EnumType.STRING)
    private TicketStatus status;

    private LocalDateTime issuedAt;
    private LocalDateTime usedAt;

    @ManyToOne
    @JoinColumn(name = "booking_id")
    private Booking booking;

    protected TicketInstance() {
    }

    public TicketInstance(String ticketCode, Booking booking) {
        this.ticketCode = ticketCode;
        this.booking = booking;
        this.status = TicketStatus.AVAILABLE;
        this.issuedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public String getTicketCode() { return ticketCode; }
    public void setTicketCode(String ticketCode) { this.ticketCode = ticketCode; }
    public TicketStatus getStatus() { return status; }
    public void setStatus(TicketStatus status) { this.status = status; }
    public LocalDateTime getIssuedAt() { return issuedAt; }
    public void setIssuedAt(LocalDateTime issuedAt) { this.issuedAt = issuedAt; }
    public LocalDateTime getUsedAt() { return usedAt; }
    public void setUsedAt(LocalDateTime usedAt) { this.usedAt = usedAt; }
    public Booking getBooking() { return booking; }
    public void setBooking(Booking booking) { this.booking = booking; }
}