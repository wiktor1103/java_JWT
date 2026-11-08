package com.example.helpdesk.ticket.dto;

import com.example.helpdesk.ticket.TicketPriority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateTicketRequest(@NotBlank String title, @NotBlank String description, TicketPriority priority, @NotNull Long createdById) {
}
