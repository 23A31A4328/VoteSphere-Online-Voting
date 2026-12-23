package com.votesphere.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "elections")
public class Election {
    public enum Status { DRAFT, ACTIVE, CLOSED }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String description;

    @Enumerated(EnumType.STRING)
    private Status status = Status.DRAFT;

    @Column(name = "created_at")
    private Instant createdAt = Instant.now();

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "closed_at")
    private Instant closedAt;

    protected Election() {
    }

    public Election(String title, String description) {
        this.title = title;
        this.description = description;
    }

    public void update(String title, String description) {
        this.title = title;
        this.description = description;
    }

    public void start() {
        status = Status.ACTIVE;
        startedAt = Instant.now();
    }

    public void close() {
        status = Status.CLOSED;
        closedAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public Status getStatus() { return status; }
    public Instant getClosedAt() { return closedAt; }
}
