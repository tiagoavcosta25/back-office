package com.costat.backoffice.user;

import com.costat.backoffice.common.DuplicateResourceException;
import com.costat.backoffice.common.PasswordHasher;
import com.costat.backoffice.common.ResourceNotFoundException;
import com.costat.backoffice.user.dto.CreateUserRequest;
import com.costat.backoffice.user.dto.UpdateUserRequest;
import com.sun.jdi.request.DuplicateRequestException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordHasher passwordHasher;

    public UserService(
            UserRepository userRepository,
            UserMapper userMapper,
            PasswordHasher passwordHasher
    ) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.passwordHasher = passwordHasher;
    }

    @Transactional
    public User createUser(CreateUserRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new DuplicateRequestException("Email already exists");
        }

        String passwordHash = passwordHasher.hash(request.password());

        User user = new User(
                request.userType(),
                request.name(),
                request.email(),
                passwordHash
        );

        return userRepository.save(user);
    }

    @Transactional
    public List<User> findAll() {
        return userRepository.findAll();
    }

    @Transactional
    public User getById(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User with id " + id + " not found!"));
    }

    @Transactional
    public User updateUser(UUID id, UpdateUserRequest request) {
        User user = getById(id);

        userRepository.findByEmail(request.email())
                .filter(existingUser -> !existingUser.getId().equals(id))
                .ifPresent(existingUser -> {
                    throw new DuplicateResourceException("Email already exists");
                });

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
