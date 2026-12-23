package com.votesphere.service;

import com.votesphere.dto.Dtos.*;
import com.votesphere.entity.Candidate;
import com.votesphere.entity.Election;
import com.votesphere.repository.CandidateRepository;
import com.votesphere.repository.ElectionRepository;
import com.votesphere.repository.VoterElectionRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Elections and candidates. */
@Service
public class ElectionService {
    private final ElectionRepository elections;
    private final CandidateRepository candidates;
    private final VoterElectionRepository participation;

    public ElectionService(ElectionRepository elections, CandidateRepository candidates,
                           VoterElectionRepository participation) {
        this.elections = elections;
        this.candidates = candidates;
        this.participation = participation;
    }

    public List<ElectionResponse> all() {
        return elections.findAllByOrderByIdDesc().stream().map(this::toResponse).toList();
    }

    @Transactional
    public ElectionResponse create(ElectionRequest request) {
        return toResponse(elections.save(new Election(request.title().trim(), request.description())));
    }

    @Transactional
    public ElectionResponse update(Long id, ElectionRequest request) {
        Election election = lockDraft(id);
        election.update(request.title().trim(), request.description());
        return toResponse(election);
    }

    @Transactional
    public void delete(Long id) {
        elections.delete(lockDraft(id));
    }

    @Transactional
    public ElectionResponse start(Long id) {
        Election election = lockDraft(id);
        if (candidates.countByElectionId(id) < 2) {
            throw new ApiException(HttpStatus.CONFLICT, "Add at least two candidates before starting");
        }
        election.start();
        return toResponse(election);
    }

    @Transactional
    public ElectionResponse close(Long id) {
        Election election = lock(id);
        if (election.getStatus() != Election.Status.ACTIVE) {
            throw new ApiException(HttpStatus.CONFLICT, "Only an active election can be closed");
        }
        election.close();
        return toResponse(election);
    }

    public List<CandidateResponse> candidates(Long electionId) {
        find(electionId);
        return candidates.findByElectionIdOrderByName(electionId).stream().map(this::toResponse).toList();
    }

    /** Voters may see candidate profiles only while the election is active. */
    public List<CandidateResponse> activeCandidates(Long electionId) {
        if (find(electionId).getStatus() != Election.Status.ACTIVE) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Active election not found");
        }
        return candidates(electionId);
    }

    @Transactional
    public CandidateResponse addCandidate(Long electionId, CandidateRequest request) {
        lockDraft(electionId);
        Candidate candidate = new Candidate(electionId, request.name().trim(), request.party(), request.bio());
        return toResponse(candidates.saveAndFlush(candidate));
    }

    @Transactional
    public CandidateResponse updateCandidate(Long candidateId, CandidateRequest request) {
        Candidate candidate = findCandidate(candidateId);
        lockDraft(candidate.getElectionId());
        candidate.update(request.name().trim(), request.party(), request.bio());
        return toResponse(candidate);
    }

    @Transactional
    public void deleteCandidate(Long candidateId) {
        Candidate candidate = findCandidate(candidateId);
        lockDraft(candidate.getElectionId());
        candidates.delete(candidate);
    }

    private Election find(Long id) {
        return elections.findById(id).orElseThrow(this::electionNotFound);
    }

    private Election lock(Long id) {
        return elections.findForUpdate(id).orElseThrow(this::electionNotFound);
    }

    private Election lockDraft(Long id) {
        Election election = lock(id);
        if (election.getStatus() != Election.Status.DRAFT) {
            throw new ApiException(HttpStatus.CONFLICT, "Only a draft election can be changed");
        }
        return election;
    }

    private Candidate findCandidate(Long id) {
        return candidates.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Candidate not found"));
    }

    private ApiException electionNotFound() {
        return new ApiException(HttpStatus.NOT_FOUND, "Election not found");
    }

    private ElectionResponse toResponse(Election e) {
        return new ElectionResponse(e.getId(), e.getTitle(), e.getDescription(), e.getStatus().name(),
                candidates.countByElectionId(e.getId()), participation.countByElectionId(e.getId()));
    }

    private CandidateResponse toResponse(Candidate c) {
        return new CandidateResponse(c.getId(), c.getName(), c.getParty(), c.getBio());
    }
}
