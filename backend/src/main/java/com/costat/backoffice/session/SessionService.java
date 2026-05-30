package com.costat.backoffice.session;

import com.costat.backoffice.common.PasswordHasher;
import com.costat.backoffice.common.exceptions.BadCredentialsException;
import com.costat.backoffice.common.exceptions.InvalidSessionException;
import com.costat.backoffice.session.dto.LoginRequest;
import com.costat.backoffice.user.User;
import com.costat.backoffice.user.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.UUID;

@Service
public class SessionService {

    @Value("${app.session.default-ttl-seconds:3600}")
    private int defaultTtlSeconds;

    private final SessionRepository sessionRepository;
    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;

    public SessionService(
            final SessionRepository sessionRepository,
            final UserRepository userRepository,
            final PasswordHasher passwordHasher
    ) {
        this.sessionRepository = sessionRepository;
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
    }

    @Transactional
    public Session login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));

        if (!passwordHasher.matches(request.password(), user.getPasswordHash())) {
            throw new BadCredentialsException("Invalid credentials");
        }

        Session session = new Session(
                user,
                defaultTtlSeconds,
                SessionState.ACTIVE
        );

        return sessionRepository.save(session);
    }

    @Transactional(readOnly = true)
    public Session getCurrentSession(String sessionToken) {
        UUID sessionId = parseSessionToken(sessionToken);

        Session session = sessionRepository.findWithUserById(sessionId)
                .orElseThrow(() -> new InvalidSessionException("Invalid session"));

        if (!session.isSessionValid()) {
            throw new InvalidSessionException("Invalid session");
        }

        return session;
    }

    @Transactional(readOnly = true)
    public AuthenticatedSession getAuthenticatedSession(String sessionToken) {
        UUID sessionId = parseSessionToken(sessionToken);

        AuthenticatedSession session = sessionRepository.findAuthenticatedById(sessionId)
                .orElseThrow(() -> new InvalidSessionException("Invalid session"));

        if (!session.isSessionValid()) {
            throw new InvalidSessionException("Invalid session");
        }

        return session;
    }

    @Transactional
    public void logout(String sessionToken) {
        UUID sessionId = parseOptionalSessionToken(sessionToken);

        if (sessionId == null) {
            return;
        }

        sessionRepository.findById(sessionId)
                .filter(Session::isSessionValid)
                .ifPresent(Session::invalidateSession);
    }

    private UUID parseSessionToken(String sessionToken) {
        if (!StringUtils.hasText(sessionToken)) {
            throw new InvalidSessionException("Invalid session");
        }

        try {
            return UUID.fromString(sessionToken);
        } catch (IllegalArgumentException exception) {
            throw new InvalidSessionException("Invalid session");
        }
    }

    private UUID parseOptionalSessionToken(String sessionToken) {
        if (sessionToken == null || sessionToken.isBlank()) {
            return null;
        }

        try {
            return UUID.fromString(sessionToken);
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }
}
