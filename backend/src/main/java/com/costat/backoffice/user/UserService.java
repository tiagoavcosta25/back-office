package com.costat.backoffice.user;

import com.costat.backoffice.common.PasswordHasher;
import com.costat.backoffice.common.exceptions.DuplicateResourceException;
import com.costat.backoffice.common.exceptions.ResourceNotFoundException;
import com.costat.backoffice.user.dto.CreateUserRequest;
import com.costat.backoffice.user.dto.UpdateUserRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.UUID;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;

    public UserService(
            UserRepository userRepository,
            PasswordHasher passwordHasher
    ) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
    }

    @Transactional
    public User createUser(CreateUserRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("Email already exists");
        }

        String passwordHash = passwordHasher.hash(request.password());

        User user = new User(
                request.role(),
                request.name(),
                request.email(),
                passwordHash
        );

        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public Page<User> findAll(Pageable pageable) {
        return userRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public User getById(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User with id " + id + " not found!"));
    }

    @Transactional(readOnly = true)
    public User getByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User with email " + email + "not found!"));
    }

    @Transactional
    public User updateUser(UUID id, UpdateUserRequest request) {
        User user = getById(id);

        userRepository.findByEmail(request.email())
                .filter(existingUser -> !existingUser.getId().equals(id))
                .ifPresent(existingUser -> {
                    throw new DuplicateResourceException("Email already exists");
                });

        user.changeRole(request.role());
        user.changeName(request.name());
        user.changeEmail(request.email());

        return user;
    }

    @Transactional
    public void deleteUser(UUID id) {
        User user = getById(id);
        userRepository.delete(user);
    }
}
