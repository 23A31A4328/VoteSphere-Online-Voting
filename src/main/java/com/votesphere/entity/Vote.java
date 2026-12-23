package com.votesphere.entity;

import jakarta.persistence.*;

/** An anonymous ballot: no voter id, no timestamp, random primary key. */
@Entity
@Table(name = "votes")
public class Vote {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(name = "election_id")
    private Long electionId;

    @Column(name = "candidate_id")
    private Long candidateId;

    protected Vote() {
    }

    public Vote(Long electionId, Long candidateId) {
        this.electionId = electionId;
        this.candidateId = candidateId;
    }
}
