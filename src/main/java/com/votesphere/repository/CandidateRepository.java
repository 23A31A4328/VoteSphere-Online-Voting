package com.votesphere.repository;

import com.votesphere.entity.Candidate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CandidateRepository extends JpaRepository<Candidate, Long> {
    List<Candidate> findByElectionIdOrderByName(Long electionId);
    long countByElectionId(Long electionId);
    boolean existsByIdAndElectionId(Long id, Long electionId);
}
