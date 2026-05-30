package com.costat.backoffice.session;

import com.costat.backoffice.auth.SessionCookieFactory;
import com.costat.backoffice.session.dto.LoginRequest;
import com.costat.backoffice.session.dto.SessionResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;

@RestController
public class SessionController {

    private final SessionService sessionService;
    private final SessionMapper sessionMapper;
    private final SessionCookieFactory sessionCookieFactory;

    public SessionController(
            SessionService sessionService,
            SessionMapper sessionMapper,
            SessionCookieFactory sessionCookieFactory
    ) {
        this.sessionService = sessionService;
        this.sessionMapper = sessionMapper;
        this.sessionCookieFactory = sessionCookieFactory;
    }

    @PostMapping("/login")
    public ResponseEntity<SessionResponse> login(
            @Valid
            @RequestBody LoginRequest request
    ) {
        Session session = sessionService.login(request);
        SessionResponse response = sessionMapper.toResponse(session);

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, sessionCookieFactory.createSessionCookie(response.id(), Duration.ofSeconds(response.ttl())).toString())
                .body(response);
    }

    @GetMapping("/session/current")
    public SessionResponse getCurrentSession(
            // Reads the optional session token cookie.
            @CookieValue(name = SessionCookieFactory.SESSION_COOKIE_NAME, required = false) String sessionToken
    ) {
        return sessionMapper.toResponse(sessionService.getCurrentSession(sessionToken));
    }

    @DeleteMapping("/session/current")
    public ResponseEntity<Void> logout(
            // Reads the optional session token cookie.
            @CookieValue(name = SessionCookieFactory.SESSION_COOKIE_NAME, required = false) String sessionToken
    ) {
        sessionService.logout(sessionToken);

        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, sessionCookieFactory.clearSessionCookie().toString())
                .build();
    }
}
