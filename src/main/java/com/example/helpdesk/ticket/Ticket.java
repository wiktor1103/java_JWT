package com.example.helpdesk.ticket;

import com.example.helpdesk.user.User;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "tickets")
public class Ticket {

    @Enumerated(EnumType.STRING)
    private TicketStatus status;

    @Enumerated(EnumType.STRING)
    private TicketPriority priority;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @ManyToOne(optional = false)
    @JoinColumn(name = "created_by_id", nullable = false)
    private User createdBy;

    @ManyToOne(optional = true)
    @JoinColumn(name = "assigned_to_id", nullable = true)
    private User assignedTo;

    private String title;
    private String description;
    private Instant createdAt;

    public Ticket() {
    }

    public Ticket(String title, String description, TicketPriority priority, User createdBy) {

        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Nie podano tytułu zgłoszenia");
        }

        if (createdBy == null) {
            throw new IllegalArgumentException("Zgłoszenie nie posiada osoby zgłaszającej");
        }

        if (priority == null) {
            this.priority = TicketPriority.MEDIUM;
        } else {
            this.priority = priority;
        }

        this.title = title;
        this.createdBy = createdBy;
        this.status = TicketStatus.OPEN;
        this.description = description;


    }

    @PrePersist
    private void onCreate() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }

    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public TicketStatus getStatus() {
        return status;
    }

    public TicketPriority getPriority() {
        return priority;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public User getCreatedBy() {
        return createdBy;
    }

    public User getAssignedTo() {
        return assignedTo;
    }
}
