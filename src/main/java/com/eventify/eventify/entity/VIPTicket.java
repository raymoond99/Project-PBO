package com.eventify.eventify.entity;

import jakarta.persistence.Entity;
import java.math.BigDecimal;

@Entity
public class VIPTicket extends Ticket {

    private String benefits;

    // Constructor
    public VIPTicket() {
    }

    // Getter
    public String getBenefits() {
        return benefits;
    }

    // Setter
    public void setBenefits(String benefits) {
        this.benefits = benefits;
    }

    // Calculate ticket price
    @Override
    public BigDecimal calculatePrice() {
        return getPrice();
    }
}