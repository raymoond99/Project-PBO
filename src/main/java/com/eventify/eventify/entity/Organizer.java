
package com.eventify.eventify.entity;

import jakarta.persistence.Entity;

@Entity
public class Organizer extends User {

    private String organizationName;

    public Organizer() {
    }

    public String getOrganizationName() {
        return organizationName;
    }

    public void setOrganizationName(String organizationName) {
        this.organizationName = organizationName;
    }
}
