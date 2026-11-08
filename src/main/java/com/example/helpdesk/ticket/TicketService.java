package com.example.helpdesk.ticket;

import com.example.helpdesk.user.User;
import com.example.helpdesk.user.UserNotFoundException;
import com.example.helpdesk.user.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TicketService {

    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;

    public TicketService(TicketRepository ticketRepository, UserRepository userRepository){
        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;
    }

    public Ticket createTicket(String title, String description, TicketPriority priority, Long createdById){
       User createdBy = userRepository.findById(createdById).orElseThrow(()->new UserNotFoundException("Nie znaleziono użytkownika"));
        return ticketRepository.save(new Ticket(title,description,priority, createdBy));
    }

    public List<Ticket> getAllTickets(){
        return ticketRepository.findAll();
    }

    public Optional<Ticket> getTicketById(Long id){
        return ticketRepository.findById(id);
    }


}
