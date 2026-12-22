package com.pharmatrack.service;

import com.pharmatrack.dto.UserRequest;
import com.pharmatrack.exception.BusinessRuleException;
import com.pharmatrack.exception.ResourceNotFoundException;
import com.pharmatrack.model.User;
import com.pharmatrack.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final AuditLogService auditLogService;

    public UserService(UserRepository userRepository, AuditLogService auditLogService) {
        this.userRepository = userRepository;
        this.auditLogService = auditLogService;
    }

    public List<User> findAll() {
        return userRepository.findAll();
    }

    @Transactional
    public User create(UserRequest req, User actor) {
        String username = req.getUsername().trim().toLowerCase();
        if (userRepository.existsByUsernameIgnoreCase(username)) {
            throw new BusinessRuleException("Username already exists: " + username);
        }
        if (req.getPassword() == null || req.getPassword().isBlank()) {
            throw new BusinessRuleException("Password is required for a new user");
        }

        User user = new User(
                username,
                PasswordUtil.hash(req.getPassword()),
                req.getFullName().trim(),
                req.getEmail().trim(),
                req.getRole()
        );
        user.setActive(req.getActive() == null || req.getActive());
        User saved = userRepository.save(user);

        auditLogService.record(actor, "USER", saved.getUsername(), "CREATED",
                null, saved.getRole().name(), "Created user " + saved.getFullName());
        return saved;
    }

    @Transactional
    public User toggleActive(Long id, User actor) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));
        if (actor.getId().equals(user.getId())) {
            throw new BusinessRuleException("You cannot deactivate your own active account");
        }
        boolean previous = user.isActive();
        user.setActive(!previous);
        User saved = userRepository.save(user);

        auditLogService.record(actor, "USER", saved.getUsername(), "STATUS_CHANGED",
                String.valueOf(previous), String.valueOf(saved.isActive()),
                "Toggled account active state");
        return saved;
    }
}
