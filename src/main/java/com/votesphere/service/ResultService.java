package com.votesphere.service;

import com.votesphere.dto.Dtos.CandidateResult;
import com.votesphere.dto.Dtos.ResultResponse;
import com.votesphere.dto.Dtos.ResultSummary;
import com.votesphere.entity.Election;
import com.votesphere.repository.CandidateRepository;
import com.votesphere.repository.ElectionRepository;
import com.votesphere.repository.VoteRepository;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ResultService {
    private final ElectionRepository elections;
    private final CandidateRepository candidates;
    private final VoteRepository votes;

    public ResultService(ElectionRepository elections, CandidateRepository candidates, VoteRepository votes) {
        this.elections = elections;
        this.candidates = candidates;
        this.votes = votes;
    }

    public List<ResultSummary> published() {
        return elections.findByStatusOrderByIdDesc(Election.Status.CLOSED).stream()
                .map(e -> new ResultSummary(e.getId(), e.getTitle(), e.getClosedAt()))
                .toList();
    }

    @Transactional(readOnly = true)
    public ResultResponse result(Long electionId) {
        Election election = elections.findById(electionId)
                .filter(e -> e.getStatus() == Election.Status.CLOSED)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Results are not published"));

        Map<Long, Long> counts = votes.countByCandidate(electionId).stream()
                .collect(Collectors.toMap(row -> (Long) row[0], row -> (Long) row[1]));
        long total = counts.values().stream().mapToLong(Long::longValue).sum();

        List<CandidateResult> rows = candidates.findByElectionIdOrderByName(electionId).stream()
                .map(c -> {
                    long n = counts.getOrDefault(c.getId(), 0L);
                    double percentage = total == 0 ? 0 : Math.round(n * 1000.0 / total) / 10.0;
                    return new CandidateResult(c.getId(), c.getName(), c.getParty(), n, percentage);
                })
                .sorted(Comparator.comparingLong(CandidateResult::votes).reversed())
                .toList();

        // More than one winner means a tie; no votes means no winner
        long top = rows.isEmpty() ? 0 : rows.get(0).votes();
        List<String> winners = rows.stream()
                .filter(r -> top > 0 && r.votes() == top)
                .map(CandidateResult::name)
                .toList();

        return new ResultResponse(election.getId(), election.getTitle(), total, winners, rows);
    }
}
