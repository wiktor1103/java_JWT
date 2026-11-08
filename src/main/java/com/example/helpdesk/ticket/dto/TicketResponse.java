package com.example.helpdesk.ticket.dto;

import com.example.helpdesk.ticket.TicketPriority;
import com.example.helpdesk.ticket.TicketStatus;

import java.time.Instant;

public record TicketResponse(Long id, String title, String description, TicketStatus status, TicketPriority priority, Instant createdAt,
                             Long createdById, Long assignedToId) {
}
