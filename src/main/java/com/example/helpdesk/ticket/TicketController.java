package com.example.helpdesk.ticket;

import com.example.helpdesk.ticket.dto.CreateTicketRequest;
import com.example.helpdesk.ticket.dto.TicketResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tickets")
public class TicketController {

    private final TicketService ticketService;
    private final TicketMapper ticketMapper;


    public TicketController(TicketService ticketService, TicketMapper ticketMapper){
        this.ticketService = ticketService;
        this.ticketMapper = ticketMapper;
    }
    @GetMapping
    public List<TicketResponse> getAllTickets(){
        return ticketService.getAllTickets().stream().map(ticketMapper::toResponse).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<TicketResponse> getTicketById(@PathVariable Long id){

    return ticketService.getTicketById(id).map(x-> ResponseEntity.ok(ticketMapper.toResponse(x))).orElseGet(()-> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<TicketResponse> createTicket(@Valid @RequestBody CreateTicketRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(ticketMapper.toResponse(ticketService.createTicket(request.title(),request.description(),request.priority(),request.createdById()))) ;
    }

}
