package com.votesphere.service;

import com.votesphere.dto.Dtos.VoterElectionResponse;
import com.votesphere.entity.Election;
import com.votesphere.entity.User;
import com.votesphere.entity.Vote;
import com.votesphere.entity.VoterElection;
import com.votesphere.repository.CandidateRepository;
import com.votesphere.repository.ElectionRepository;
import com.votesphere.repository.VoteRepository;
import com.votesphere.repository.VoterElectionRepository;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VotingService {
    private final UserService userService;
    private final ElectionRepository elections;
    private final CandidateRepository candidates;
    private final VoterElectionRepository participation;
    private final VoteRepository votes;

    public VotingService(UserService userService, ElectionRepository elections, CandidateRepository candidates,
                         VoterElectionRepository participation, VoteRepository votes) {
        this.userService = userService;
        this.elections = elections;
        this.candidates = candidates;
        this.participation = participation;
        this.votes = votes;
    }

    public List<VoterElectionResponse> activeElections(String email) {
        User voter = userService.getByEmail(email);
        return elections.findByStatusOrderByIdDesc(Election.Status.ACTIVE).stream()
                .map(e -> new VoterElectionResponse(e.getId(), e.getTitle(), e.getDescription(),
                        participation.existsByElectionIdAndVoterId(e.getId(), voter.getId())))
                .toList();
    }

    /** Both inserts succeed together or neither does. */
    @Transactional
    public void castVote(String email, Long electionId, Long candidateId) {
        User voter = userService.getByEmail(email);
        if (!voter.isApproved()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Your account is not approved to vote");
        }
        Election election = elections.findForVoting(electionId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Election not found"));
        if (election.getStatus() != Election.Status.ACTIVE) {
            throw new ApiException(HttpStatus.CONFLICT, "This election is not open for voting");
        }
        if (!candidates.existsByIdAndElectionId(candidateId, electionId)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "That candidate is not in this election");
        }
        if (participation.existsByElectionIdAndVoterId(electionId, voter.getId())) {
            throw alreadyVoted();
        }
        try {
            // The unique constraint stops two simultaneous requests from both passing
            participation.saveAndFlush(new VoterElection(electionId, voter.getId()));
        } catch (DataIntegrityViolationException e) {
            throw alreadyVoted();
        }
        votes.save(new Vote(electionId, candidateId));
    }

    private ApiException alreadyVoted() {
        return new ApiException(HttpStatus.CONFLICT, "You have already voted in this election");
    }
}
