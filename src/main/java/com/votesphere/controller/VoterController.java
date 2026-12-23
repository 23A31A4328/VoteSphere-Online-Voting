package com.votesphere.controller;

import com.votesphere.dto.Dtos.CandidateResponse;
import com.votesphere.dto.Dtos.VoteRequest;
import com.votesphere.dto.Dtos.VoterElectionResponse;
import com.votesphere.service.ElectionService;
import com.votesphere.service.VotingService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/voter")
public class VoterController {
    private final VotingService votingService;
    private final ElectionService electionService;

    public VoterController(VotingService votingService, ElectionService electionService) {
        this.votingService = votingService;
        this.electionService = electionService;
    }

    @GetMapping("/elections")
    public List<VoterElectionResponse> elections(Principal principal) {
        return votingService.activeElections(principal.getName());
    }

    @GetMapping("/elections/{id}/candidates")
    public List<CandidateResponse> candidates(@PathVariable("id") Long id) {
        return electionService.activeCandidates(id);
    }

    @PostMapping("/elections/{id}/vote")
    @ResponseStatus(HttpStatus.CREATED)
    public void vote(@PathVariable("id") Long id, @Valid @RequestBody VoteRequest request, Principal principal) {
        votingService.castVote(principal.getName(), id, request.candidateId());
    }
}
