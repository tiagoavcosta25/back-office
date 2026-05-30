package com.costat.backoffice.session;

import com.costat.backoffice.common.PasswordHasher;
import com.costat.backoffice.common.exceptions.BadCredentialsException;
import com.costat.backoffice.common.exceptions.InvalidSessionException;
import com.costat.backoffice.session.dto.LoginRequest;
import com.costat.backoffice.user.User;
import com.costat.backoffice.user.UserRepository;
import com.costat.backoffice.user.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SessionServiceTest {

    @Mock
    private SessionRepository sessionRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordHasher passwordHasher;

    private SessionService sessionService;

    @BeforeEach
    void setUp() {
        sessionService = new SessionService(sessionRepository, userRepository, passwordHasher);
        ReflectionTestUtils.setField(sessionService, "defaultTtlSeconds", 120);
    }

    @Test
    void loginCreatesActiveSessionWhenCredentialsMatch() {
        User user = new User(UserRole.ADMIN, "Alice", "alice@example.com", "hashed-secret");
        LoginRequest request = new LoginRequest("alice@example.com", "secret123");

        when(userRepository.findByEmail("alice@example.com")).thenReturn(Optional.of(user));
        when(passwordHasher.matches("secret123", "hashed-secret")).thenReturn(true);
        when(sessionRepository.save(any(Session.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Session result = sessionService.login(request);

        ArgumentCaptor<Session> sessionCaptor = ArgumentCaptor.forClass(Session.class);
        verify(sessionRepository).save(sessionCaptor.capture());
        assertThat(result).isSameAs(sessionCaptor.getValue());
        assertThat(result.getUser()).isSameAs(user);
        assertThat(result.getTtl()).isEqualTo(120);
        assertThat(result.getSessionState()).isEqualTo(SessionState.ACTIVE);
    }

    @Test
    void loginRejectsUnknownEmailWithBadCredentials() {
        LoginRequest request = new LoginRequest("missing@example.com", "secret123");

        when(userRepository.findByEmail("missing@example.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> sessionService.login(request))
                .isInstanceOf(BadCredentialsException.class)
                .hasMessage("Invalid credentials");

        verifyNoInteractions(passwordHasher);
        verify(sessionRepository, never()).save(any());
    }

    @Test
    void loginRejectsWrongPasswordWithBadCredentials() {
        User user = new User(UserRole.ADMIN, "Alice", "alice@example.com", "hashed-secret");
        LoginRequest request = new LoginRequest("alice@example.com", "wrongpass");

        when(userRepository.findByEmail("alice@example.com")).thenReturn(Optional.of(user));
        when(passwordHasher.matches("wrongpass", "hashed-secret")).thenReturn(false);

        assertThatThrownBy(() -> sessionService.login(request))
                .isInstanceOf(BadCredentialsException.class)
                .hasMessage("Invalid credentials");

        verify(sessionRepository, never()).save(any());
    }

    @Test
    void getCurrentSessionReturnsActiveUnexpiredSession() {
        UUID id = UUID.randomUUID();
        Session session = newSession(id, SessionState.ACTIVE, LocalDateTime.now().minusSeconds(30), 120);

        when(sessionRepository.findWithUserById(id)).thenReturn(Optional.of(session));

        assertThat(sessionService.getCurrentSession(id.toString())).isSameAs(session);
    }

    @Test
    void getCurrentSessionRejectsExpiredSession() {
        UUID id = UUID.randomUUID();
        Session session = newSession(id, SessionState.ACTIVE, LocalDateTime.now().minusSeconds(300), 120);

        when(sessionRepository.findWithUserById(id)).thenReturn(Optional.of(session));

        assertThatThrownBy(() -> sessionService.getCurrentSession(id.toString()))
                .isInstanceOf(InvalidSessionException.class)
                .hasMessage("Invalid session");
    }

    @Test
    void getCurrentSessionRejectsInvalidatedSession() {
        UUID id = UUID.randomUUID();
        Session session = newSession(id, SessionState.EXPIRED, LocalDateTime.now().minusSeconds(30), 120);

        when(sessionRepository.findWithUserById(id)).thenReturn(Optional.of(session));

        assertThatThrownBy(() -> sessionService.getCurrentSession(id.toString()))
                .isInstanceOf(InvalidSessionException.class)
                .hasMessage("Invalid session");
    }

    @Test
    void getCurrentSessionRejectsMissingSessionToken() {
        assertThatThrownBy(() -> sessionService.getCurrentSession(null))
                .isInstanceOf(InvalidSessionException.class)
                .hasMessage("Invalid session");
    }

    @Test
    void getCurrentSessionRejectsMalformedSessionToken() {
        assertThatThrownBy(() -> sessionService.getCurrentSession("not-a-uuid"))
                .isInstanceOf(InvalidSessionException.class)
                .hasMessage("Invalid session");
    }

    @Test
    void getCurrentSessionRejectsMissingSessionRecord() {
        UUID id = UUID.randomUUID();

        when(sessionRepository.findWithUserById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> sessionService.getCurrentSession(id.toString()))
                .isInstanceOf(InvalidSessionException.class)
                .hasMessage("Invalid session");
    }

    @Test
    void logoutInvalidatesActiveSession() {
        UUID id = UUID.randomUUID();
        Session session = newSession(id, SessionState.ACTIVE, LocalDateTime.now().minusSeconds(30), 120);

        when(sessionRepository.findById(id)).thenReturn(Optional.of(session));

        sessionService.logout(id.toString());

        assertThat(session.getSessionState()).isEqualTo(SessionState.EXPIRED);
    }

    @Test
    void getAuthenticatedSessionReturnsActiveUnexpiredProjection() {
        UUID id = UUID.randomUUID();
        AuthenticatedSession session = newAuthenticatedSession(id, SessionState.ACTIVE, LocalDateTime.now().minusSeconds(30), 120);

        when(sessionRepository.findAuthenticatedById(id)).thenReturn(Optional.of(session));

        assertThat(sessionService.getAuthenticatedSession(id.toString())).isSameAs(session);
    }

    @Test
    void getAuthenticatedSessionRejectsExpiredProjection() {
        UUID id = UUID.randomUUID();
        AuthenticatedSession session = newAuthenticatedSession(id, SessionState.ACTIVE, LocalDateTime.now().minusSeconds(300), 120);

        when(sessionRepository.findAuthenticatedById(id)).thenReturn(Optional.of(session));

        assertThatThrownBy(() -> sessionService.getAuthenticatedSession(id.toString()))
                .isInstanceOf(InvalidSessionException.class)
                .hasMessage("Invalid session");
    }

    private static Session newSession(UUID id, SessionState state, LocalDateTime createdAt, int ttl) {
        User user = new User(UserRole.ADMIN, "Alice", "alice@example.com", "hashed-secret");
        Session session = new Session(user, ttl, state);
        ReflectionTestUtils.setField(session, "id", id);
        ReflectionTestUtils.setField(session, "createdAt", createdAt);
        return session;
    }

    private static AuthenticatedSession newAuthenticatedSession(UUID id, SessionState state, LocalDateTime createdAt, int ttl) {
        return new AuthenticatedSession(id, UUID.randomUUID(), UserRole.ADMIN, ttl, state, createdAt);
    }
}
