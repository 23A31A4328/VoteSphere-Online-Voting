package com.votesphere.entity;

import jakarta.persistence.*;
import java.time.Instant;

/** Records that a voter has voted in an election, never for whom. */
@Entity
@Table(name = "voter_elections")
public class VoterElection {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "election_id")
    private Long electionId;

    @Column(name = "voter_id")
    private Long voterId;

    @Column(name = "voted_at")
    private Instant votedAt = Instant.now();

    protected VoterElection() {
    }

    public VoterElection(Long electionId, Long voterId) {
        this.electionId = electionId;
        this.voterId = voterId;
    }
}
