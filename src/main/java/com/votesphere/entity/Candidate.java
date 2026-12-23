package com.votesphere.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "candidates")
public class Candidate {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "election_id")
    private Long electionId;

    private String name;
    private String party;
    private String bio;

    protected Candidate() {
    }

    public Candidate(Long electionId, String name, String party, String bio) {
        this.electionId = electionId;
        update(name, party, bio);
    }

    public void update(String name, String party, String bio) {
        this.name = name;
        this.party = party;
        this.bio = bio;
    }

    public Long getId() { return id; }
    public Long getElectionId() { return electionId; }
    public String getName() { return name; }
    public String getParty() { return party; }
    public String getBio() { return bio; }
}
