package com.votesphere.service;

import com.votesphere.dto.Dtos.RegisterRequest;
import com.votesphere.dto.Dtos.UserResponse;
import com.votesphere.entity.User;
import com.votesphere.repository.UserRepository;
import com.votesphere.repository.VoterElectionRepository;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {
    private final UserRepository users;
    private final VoterElectionRepository participation;
    private final PasswordEncoder encoder;

    public UserService(UserRepository users, VoterElectionRepository participation, PasswordEncoder encoder) {
        this.users = users;
        this.participation = participation;
        this.encoder = encoder;
    }

    public static String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        String email = normalizeEmail(request.email());
        // BCrypt accepts at most 72 bytes
        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Password is too long");
        }
        if (users.existsByEmail(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "This email is already registered");
        }
        User user = new User(request.fullName().trim(), email,
                encoder.encode(request.password()), User.Role.VOTER, false);
        return toResponse(users.save(user));
    }

    public User getByEmail(String email) {
        return users.findByEmail(email)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Please log in again"));
    }

    public UserResponse me(String email) {
        return toResponse(getByEmail(email));
    }

    public List<UserResponse> voters() {
        return users.findByRoleOrderByFullName(User.Role.VOTER).stream().map(this::toResponse).toList();
    }

    @Transactional
    public UserResponse setApproval(Long id, boolean approved) {
        User voter = findVoter(id);
        voter.setApproved(approved);
        return toResponse(voter);
    }

    @Transactional
    public void delete(Long id) {
        User voter = findVoter(id);
        if (participation.existsByVoterId(id)) {
            throw new ApiException(HttpStatus.CONFLICT, "This voter has voted. Block the account instead.");
        }
        users.delete(voter);
    }

    private User findVoter(Long id) {
        return users.findById(id)
                .filter(u -> u.getRole() == User.Role.VOTER)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Voter not found"));
    }

    private UserResponse toResponse(User u) {
        return new UserResponse(u.getId(), u.getFullName(), u.getEmail(), u.getRole().name(), u.isApproved());
    }
}
