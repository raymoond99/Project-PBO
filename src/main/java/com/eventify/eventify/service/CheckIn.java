package com.eventify.eventify.service;

import com.eventify.eventify.entity.TicketInstance;

public interface CheckIn {

    boolean validateTicket(TicketInstance ticket);

}