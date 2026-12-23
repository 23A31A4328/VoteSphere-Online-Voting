package com.votesphere.controller;

import com.votesphere.dto.Dtos.*;
import com.votesphere.service.ElectionService;
import com.votesphere.service.UserService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final UserService userService;
    private final ElectionService electionService;

    public AdminController(UserService userService, ElectionService electionService) {
        this.userService = userService;
        this.electionService = electionService;
    }

    @GetMapping("/voters")
    public List<UserResponse> voters() {
        return userService.voters();
    }

    @PutMapping("/voters/{id}/approval")
    public UserResponse approval(@PathVariable("id") Long id, @Valid @RequestBody ApprovalRequest request) {
        return userService.setApproval(id, request.approved());
    }

    @DeleteMapping("/voters/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteVoter(@PathVariable("id") Long id) {
        userService.delete(id);
    }

    @GetMapping("/elections")
    public List<ElectionResponse> elections() {
        return electionService.all();
    }

    @PostMapping("/elections")
    @ResponseStatus(HttpStatus.CREATED)
    public ElectionResponse create(@Valid @RequestBody ElectionRequest request) {
        return electionService.create(request);
    }

    @PutMapping("/elections/{id}")
    public ElectionResponse update(@PathVariable("id") Long id, @Valid @RequestBody ElectionRequest request) {
        return electionService.update(id, request);
    }

    @DeleteMapping("/elections/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") Long id) {
        electionService.delete(id);
    }

    @PostMapping("/elections/{id}/start")
    public ElectionResponse start(@PathVariable("id") Long id) {
        return electionService.start(id);
    }

    @PostMapping("/elections/{id}/close")
    public ElectionResponse close(@PathVariable("id") Long id) {
        return electionService.close(id);
    }

    @GetMapping("/elections/{id}/candidates")
    public List<CandidateResponse> candidates(@PathVariable("id") Long id) {
        return electionService.candidates(id);
    }

    @PostMapping("/elections/{id}/candidates")
    @ResponseStatus(HttpStatus.CREATED)
    public CandidateResponse addCandidate(@PathVariable("id") Long id,
                                          @Valid @RequestBody CandidateRequest request) {
        return electionService.addCandidate(id, request);
    }

    @PutMapping("/candidates/{id}")
    public CandidateResponse updateCandidate(@PathVariable("id") Long id,
                                             @Valid @RequestBody CandidateRequest request) {
        return electionService.updateCandidate(id, request);
    }

    @DeleteMapping("/candidates/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCandidate(@PathVariable("id") Long id) {
        electionService.deleteCandidate(id);
    }
}
