package com.votesphere.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;

/** Request and response bodies of the REST API. */
public final class Dtos {
    private Dtos() {
    }

    // Requests
    public record RegisterRequest(
            @NotBlank @Size(max = 100) String fullName,
            @NotBlank @Email @Size(max = 150) String email,
            @NotBlank @Size(min = 8, max = 72) String password) {
    }

    public record LoginRequest(@NotBlank String email, @NotBlank String password) {
    }

    public record ElectionRequest(
            @NotBlank @Size(max = 150) String title,
            @Size(max = 1000) String description) {
    }

    public record CandidateRequest(
            @NotBlank @Size(max = 100) String name,
            @Size(max = 100) String party,
            @Size(max = 1000) String bio) {
    }

    public record ApprovalRequest(@NotNull Boolean approved) {
    }

    public record VoteRequest(@NotNull Long candidateId) {
    }

    // Responses
    public record UserResponse(Long id, String fullName, String email, String role, boolean approved) {
    }

    public record ElectionResponse(Long id, String title, String description, String status,
                                   long candidateCount, long votesCast) {
    }

    public record VoterElectionResponse(Long id, String title, String description, boolean hasVoted) {
    }

    public record CandidateResponse(Long id, String name, String party, String bio) {
    }

    public record ResultSummary(Long electionId, String title, Instant closedAt) {
    }

    public record CandidateResult(Long candidateId, String name, String party, long votes, double percentage) {
    }

    public record ResultResponse(Long electionId, String title, long totalVotes,
                                 List<String> winners, List<CandidateResult> candidates) {
    }
}
