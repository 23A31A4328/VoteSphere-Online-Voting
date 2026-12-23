package com.votesphere.repository;

import com.votesphere.entity.VoterElection;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VoterElectionRepository extends JpaRepository<VoterElection, Long> {
    boolean existsByElectionIdAndVoterId(Long electionId, Long voterId);
    boolean existsByVoterId(Long voterId);
    long countByElectionId(Long electionId);
}
