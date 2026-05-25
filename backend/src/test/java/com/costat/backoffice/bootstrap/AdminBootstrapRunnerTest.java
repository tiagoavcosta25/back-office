package com.costat.backoffice.bootstrap;

import com.costat.backoffice.common.PasswordHasher;
import com.costat.backoffice.user.User;
import com.costat.backoffice.user.UserRepository;
import com.costat.backoffice.user.UserType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminBootstrapRunnerTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordHasher passwordHasher;

    private AdminBootstrapRunner runner;

    @BeforeEach
    void setUp() {
        runner = new AdminBootstrapRunner(userRepository, passwordHasher);
    }

    @Test
    void doesNothingWhenDisabled() throws Exception {
        setConfig(false, "", "", "");

        runner.run(new DefaultApplicationArguments());

        verifyNoInteractions(userRepository, passwordHasher);
    }

    @Test
    void doesNothingWhenAdminAlreadyExists() throws Exception {
        setConfig(true, "Admin", "admin@example.com", "secret123");
        when(userRepository.existsByEmail("admin@example.com")).thenReturn(true);

        runner.run(new DefaultApplicationArguments());

        verify(userRepository).existsByEmail("admin@example.com");
        verify(userRepository, never()).save(any());
        verifyNoInteractions(passwordHasher);
    }

    @Test
    void createsAdminWhenEnabledAndMissing() throws Exception {
        setConfig(true, "Admin", "admin@example.com", "secret123");
        when(userRepository.existsByEmail("admin@example.com")).thenReturn(false);
        when(passwordHasher.hash("secret123")).thenReturn("hashed-secret");

        runner.run(new DefaultApplicationArguments());

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());

        User admin = userCaptor.getValue();
        assertThat(admin.getUserType()).isEqualTo(UserType.ADMIN);
        assertThat(admin.getName()).isEqualTo("Admin");
        assertThat(admin.getEmail()).isEqualTo("admin@example.com");
        assertThat(admin.getPasswordHash()).isEqualTo("hashed-secret");
    }

    @Test
    void failsWhenEnabledWithoutRequiredConfig() {
        setConfig(true, "Admin", "", "secret123");

        assertThatThrownBy(() -> runner.run(new DefaultApplicationArguments()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("app.bootstrap.admin.email must be set when app.bootstrap.admin.enabled=true");

        verifyNoInteractions(userRepository, passwordHasher);
    }

    private void setConfig(boolean enabled, String name, String email, String password) {
        ReflectionTestUtils.setField(runner, "enabled", enabled);
        ReflectionTestUtils.setField(runner, "name", name);
        ReflectionTestUtils.setField(runner, "email", email);
        ReflectionTestUtils.setField(runner, "password", password);
    }
}
