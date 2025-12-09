package com.company.helloworld.service;

import org.springframework.stereotype.Service;

@Service
public class TicketService {

    public void cancle(String ticketNo, String name){
        System.out.printf("Cancle Ticket: ticketNo=%s name=%s %n", ticketNo, name);
    }

}
