package com.example.helpdesk.ticket;

import com.example.helpdesk.ticket.dto.TicketResponse;
import org.springframework.stereotype.Component;

@Component
public class TicketMapper {

    public TicketResponse toResponse(Ticket ticket) {

        Long assignedToId = (ticket.getAssignedTo() == null) ? null : ticket.getAssignedTo().getId();

        return new TicketResponse(ticket.getId(), ticket.getTitle(), ticket.getDescription(), ticket.getStatus(),
                ticket.getPriority(), ticket.getCreatedAt(), ticket.getCreatedBy().getId(), assignedToId);
    }

}
