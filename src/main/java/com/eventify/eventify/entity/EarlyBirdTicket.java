package com.eventify.eventify.entity;

import jakarta.persistence.Entity;
import java.math.BigDecimal;

@Entity
public class EarlyBirdTicket extends Ticket {

    private BigDecimal discountPercentage;

    // Constructor
    public EarlyBirdTicket() {
    }

    // Getter
    public BigDecimal getDiscountPercentage() {
        return discountPercentage;
    }

    // Setter
    public void setDiscountPercentage(BigDecimal discountPercentage) {
        this.discountPercentage = discountPercentage;
    }

    // Calculate discounted price
    public BigDecimal calculatePrice() {
        BigDecimal discount = getPrice()
                .multiply(discountPercentage)
                .divide(new BigDecimal("100"));

        return getPrice().subtract(discount);
    }
}