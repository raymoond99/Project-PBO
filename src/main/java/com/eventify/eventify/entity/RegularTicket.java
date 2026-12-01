package com.eventify.eventify.entity;

import jakarta.persistence.Entity;
import java.math.BigDecimal;

@Entity
public class RegularTicket extends Ticket {

    public RegularTicket() {
    }

    @Override
    public BigDecimal calculatePrice() {
        return getPrice();
    }
}