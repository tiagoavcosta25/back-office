package com.costat.backoffice.user;

import com.costat.backoffice.common.PasswordHasher;
import com.costat.backoffice.common.exceptions.DuplicateResourceException;
import com.costat.backoffice.common.exceptions.ResourceNotFoundException;
import com.costat.backoffice.user.dto.CreateUserRequest;
import com.costat.backoffice.user.dto.UpdateUserRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordHasher passwordHasher;

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService(userRepository, passwordHasher);
    }

    @Test
    void createUserHashesPasswordAndSavesUser() {
        CreateUserRequest request = new CreateUserRequest(
                UserRole.ADMIN,
                "Alice",
                "alice@example.com",
                "secret123"
        );

        when(userRepository.existsByEmail("alice@example.com")).thenReturn(false);
        when(passwordHasher.hash("secret123")).thenReturn("hashed-secret");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User result = userService.createUser(request);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        assertThat(result).isSameAs(userCaptor.getValue());
        assertThat(result.getRole()).isEqualTo(UserRole.ADMIN);
        assertThat(result.getName()).isEqualTo("Alice");
        assertThat(result.getEmail()).isEqualTo("alice@example.com");
        verify(passwordHasher).hash("secret123");
    }

    @Test
    void createUserRejectsDuplicateEmail() {
        CreateUserRequest request = new CreateUserRequest(
                UserRole.READ_ONLY,
                "Bob",
                "bob@example.com",
                "secret123"
        );

        when(userRepository.existsByEmail("bob@example.com")).thenReturn(true);

        assertThatThrownBy(() -> userService.createUser(request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessage("Email already exists");

        verify(userRepository, never()).save(any());
        verifyNoInteractions(passwordHasher);
    }

    @Test
    void findAllDelegatesPageableToRepository() {
        Pageable pageable = PageRequest.of(2, 25);
        Page<User> page = new PageImpl<>(List.of(newUser("Alice", "alice@example.com")), pageable, 1);

        when(userRepository.findAll(pageable)).thenReturn(page);

        Page<User> result = userService.findAll(pageable);

        assertThat(result).isSameAs(page);
        verify(userRepository).findAll(pageable);
    }

    @Test
    void getByIdReturnsUser() {
        UUID id = UUID.randomUUID();
        User user = newUser("Alice", "alice@example.com");

        when(userRepository.findById(id)).thenReturn(Optional.of(user));

        User result = userService.getById(id);

        assertThat(result).isSameAs(user);
        verify(userRepository).findById(id);
    }

    @Test
    void getByIdThrowsWhenMissing() {
        UUID id = UUID.randomUUID();

        when(userRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getById(id))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("User with id " + id + " not found!");
    }

    @Test
    void getByEmailReturnsUser() {
        User user = newUser("Alice", "alice@example.com");

        when(userRepository.findByEmail("alice@example.com")).thenReturn(Optional.of(user));

        User result = userService.getByEmail("alice@example.com");

        assertThat(result).isSameAs(user);
        verify(userRepository).findByEmail("alice@example.com");
    }

    @Test
    void getByEmailThrowsWhenMissing() {
        when(userRepository.findByEmail("missing@example.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getByEmail("missing@example.com"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("User with email missing@example.comnot found!");
    }

    @Test
    void deleteUserDeletesResolvedEntity() {
        UUID id = UUID.randomUUID();
        User user = newUser("Alice", "alice@example.com");

        when(userRepository.findById(id)).thenReturn(Optional.of(user));

        userService.deleteUser(id);

        verify(userRepository).delete(user);
    }

    @Test
    void updateUserAppliesChangesOnManagedEntity() {
        UUID id = UUID.randomUUID();
        User user = newUser("Alice", "alice@example.com");
        UpdateUserRequest request = new UpdateUserRequest(UserRole.READ_ONLY, "Alice Updated", "alice.updated@example.com");

        when(userRepository.findById(id)).thenReturn(Optional.of(user));
        when(userRepository.findByEmail("alice.updated@example.com")).thenReturn(Optional.empty());

        User result = userService.updateUser(id, request);

        assertThat(result.getName()).isEqualTo("Alice Updated");
        assertThat(result.getEmail()).isEqualTo("alice.updated@example.com");
        assertThat(result.getRole()).isEqualTo(UserRole.READ_ONLY);
    }

    private static User newUser(String name, String email) {
        return new User(UserRole.ADMIN, name, email, "hashed");
    }
}
