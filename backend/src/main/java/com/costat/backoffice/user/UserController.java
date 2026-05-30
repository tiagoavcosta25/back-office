package com.costat.backoffice.user;

import com.costat.backoffice.user.dto.CreateUserRequest;
import com.costat.backoffice.user.dto.UpdateUserRequest;
import com.costat.backoffice.user.dto.UserResponse;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

// Exposes user endpoints as REST operations.
@RestController
// Uses the user route prefix.
@RequestMapping("/users")
public class UserController {

    private final UserService userService;
    private final UserMapper userMapper;

    public UserController(UserService userService, UserMapper userMapper) {
        this.userService = userService;
        this.userMapper = userMapper;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse createUser(
            @Valid
            @RequestBody CreateUserRequest request
    ) {
        User user = userService.createUser(request);

        return userMapper.toResponse(user);
    }

    @GetMapping
    public Page<UserResponse> findAll(
            // Expands pagination fields in the generated OpenAPI documentation.
            @ParameterObject Pageable pageable
    ) {
        return userService.findAll(pageable)
                .map(userMapper::toResponse);
    }

    @GetMapping("/{id}")
    public UserResponse getById(
            @PathVariable UUID id
    ) {
        User user = userService.getById(id);

        return userMapper.toResponse(user);
    }

    @GetMapping("/email/{email}")
    public UserResponse getByEmail(
            @PathVariable String email
    ) {
        User user = userService.getByEmail(email);

        return userMapper.toResponse(user);
    }

    @PutMapping("/{id}")
    public UserResponse updateUser(
            @PathVariable UUID id,
            @Valid
            @RequestBody UpdateUserRequest request
    ) {
        User user = userService.updateUser(id, request);

        return userMapper.toResponse(user);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(
            @PathVariable UUID id
    ) {
        userService.deleteUser(id);
    }
}
