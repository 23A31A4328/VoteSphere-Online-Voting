package com.votesphere.repository;

import com.votesphere.entity.Vote;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface VoteRepository extends JpaRepository<Vote, String> {
    /** Each row is [candidateId, voteCount]. */
    @Query("select v.candidateId, count(v) from Vote v where v.electionId = :electionId group by v.candidateId")
    List<Object[]> countByCandidate(@Param("electionId") Long electionId);
}
