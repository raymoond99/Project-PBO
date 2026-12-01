
package com.eventify.eventify.entity;

import jakarta.persistence.Entity;

@Entity
public class Participant extends User {

    private String phoneNumber;

    public Participant() {
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
}
