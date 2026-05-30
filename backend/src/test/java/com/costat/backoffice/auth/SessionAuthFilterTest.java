package com.costat.backoffice.auth;

import com.costat.backoffice.common.exceptions.InvalidSessionException;
import com.costat.backoffice.session.AuthenticatedSession;
import com.costat.backoffice.session.SessionService;
import com.costat.backoffice.session.SessionState;
import com.costat.backoffice.user.UserRole;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SessionAuthFilterTest {

    @Mock
    private SessionService sessionService;

    @Mock
    private FilterChain filterChain;

    private SessionAuthFilter sessionAuthFilter;

    @BeforeEach
    void setUp() {
        SessionCookieFactory sessionCookieFactory = new SessionCookieFactory();
        ReflectionTestUtils.setField(sessionCookieFactory, "sessionCookieSecure", true);
        sessionAuthFilter = new SessionAuthFilter(sessionService, sessionCookieFactory);
    }

    @Test
    void validSessionContinuesFilterChain() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/users");
        request.setServletPath("/users");
        request.setCookies(new Cookie("session_token", "session-id"));
        MockHttpServletResponse response = new MockHttpServletResponse();

        when(sessionService.getAuthenticatedSession("session-id")).thenReturn(newAuthenticatedSession(UserRole.READ_ONLY));

        sessionAuthFilter.doFilter(request, response, filterChain);

        verify(sessionService).getAuthenticatedSession("session-id");
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void readOnlySessionCannotAccessMutatingEndpoints() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/users");
        request.setServletPath("/users");
        request.setCookies(new Cookie("session_token", "session-id"));
        MockHttpServletResponse response = new MockHttpServletResponse();

        when(sessionService.getAuthenticatedSession("session-id")).thenReturn(newAuthenticatedSession(UserRole.READ_ONLY));

        sessionAuthFilter.doFilter(request, response, filterChain);

        assertThat(response.getStatus()).isEqualTo(403);
        assertThat(response.getContentAsString()).contains("\"status\":403");
        assertThat(response.getContentAsString()).contains("\"message\":\"Insufficient permissions\"");
        verify(filterChain, never()).doFilter(any(), any());
    }

    @Test
    void adminSessionCanAccessMutatingEndpoints() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/users");
        request.setServletPath("/users");
        request.setCookies(new Cookie("session_token", "session-id"));
        MockHttpServletResponse response = new MockHttpServletResponse();

        when(sessionService.getAuthenticatedSession("session-id")).thenReturn(newAuthenticatedSession(UserRole.ADMIN));

        sessionAuthFilter.doFilter(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
    }

    @Test
    void readOnlySessionCanLogout() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("DELETE", "/session/current");
        request.setServletPath("/session/current");
        request.setCookies(new Cookie("session_token", "session-id"));
        MockHttpServletResponse response = new MockHttpServletResponse();

        when(sessionService.getAuthenticatedSession("session-id")).thenReturn(newAuthenticatedSession(UserRole.READ_ONLY));

        sessionAuthFilter.doFilter(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
    }

    @Test
    void missingSessionReturnsUnauthorizedAndClearsCookie() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/users");
        request.setServletPath("/users");
        MockHttpServletResponse response = new MockHttpServletResponse();

        when(sessionService.getAuthenticatedSession(null)).thenThrow(new InvalidSessionException("Invalid session"));

        sessionAuthFilter.doFilter(request, response, filterChain);

        assertThat(response.getStatus()).isEqualTo(401);
        assertThat(response.getContentType()).isEqualTo("application/json");
        assertThat(response.getContentAsString()).contains("\"status\":401");
        assertThat(response.getContentAsString()).contains("\"message\":\"Invalid session\"");
        assertThat(response.getHeader(HttpHeaders.SET_COOKIE)).contains("session_token=");
        assertThat(response.getHeader(HttpHeaders.SET_COOKIE)).contains("Max-Age=0");
        verify(filterChain, never()).doFilter(any(), any());
    }

    @Test
    void invalidSessionReturnsUnauthorizedAndClearsCookie() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/users");
        request.setServletPath("/users");
        request.setCookies(new Cookie("session_token", "expired-session"));
        MockHttpServletResponse response = new MockHttpServletResponse();

        when(sessionService.getAuthenticatedSession("expired-session")).thenThrow(new InvalidSessionException("Invalid session"));

        sessionAuthFilter.doFilter(request, response, filterChain);

        assertThat(response.getStatus()).isEqualTo(401);
        assertThat(response.getHeader(HttpHeaders.SET_COOKIE)).contains("Max-Age=0");
        verify(filterChain, never()).doFilter(any(), any());
    }

    @Test
    void loginEndpointIsNotFiltered() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/login");
        request.setServletPath("/login");
        MockHttpServletResponse response = new MockHttpServletResponse();

        sessionAuthFilter.doFilter(request, response, filterChain);

        verifyNoInteractions(sessionService);
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void currentSessionEndpointRequiresValidSession() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/session/current");
        request.setServletPath("/session/current");
        request.setCookies(new Cookie("session_token", "session-id"));
        MockHttpServletResponse response = new MockHttpServletResponse();

        when(sessionService.getAuthenticatedSession("session-id")).thenReturn(newAuthenticatedSession(UserRole.READ_ONLY));

        sessionAuthFilter.doFilter(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
    }

    @Test
    void optionsRequestsAreNotFiltered() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("OPTIONS", "/users");
        request.setServletPath("/users");
        MockHttpServletResponse response = new MockHttpServletResponse();

        sessionAuthFilter.doFilter(request, response, filterChain);

        verifyNoInteractions(sessionService);
        verify(filterChain).doFilter(request, response);
    }

    private static AuthenticatedSession newAuthenticatedSession(UserRole role) {
        return new AuthenticatedSession(
                UUID.randomUUID(),
                UUID.randomUUID(),
                role,
                120,
                SessionState.ACTIVE,
                LocalDateTime.now()
        );
    }
}
