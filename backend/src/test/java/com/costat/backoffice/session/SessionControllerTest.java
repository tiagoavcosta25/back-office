package com.costat.backoffice.session;

import com.costat.backoffice.auth.SessionCookieFactory;
import com.costat.backoffice.session.dto.LoginRequest;
import com.costat.backoffice.session.dto.SessionResponse;
import com.costat.backoffice.session.dto.SessionUserResponse;
import com.costat.backoffice.user.UserRole;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

@ExtendWith(MockitoExtension.class)
class SessionControllerTest {

    @Mock
    private SessionService sessionService;

    @Mock
    private SessionMapper sessionMapper;

    private SessionCookieFactory sessionCookieFactory;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        sessionCookieFactory = new SessionCookieFactory();
        ReflectionTestUtils.setField(sessionCookieFactory, "sessionCookieSecure", true);
        SessionController sessionController = new SessionController(sessionService, sessionMapper, sessionCookieFactory);
        mockMvc = standaloneSetup(sessionController).build();
    }

    @Test
    void loginSetsHttpOnlySessionCookieAndReturnsSession() throws Exception {
        Session session = newSession();
        SessionResponse response = newResponse();

        when(sessionService.login(any(LoginRequest.class))).thenReturn(session);
        when(sessionMapper.toResponse(session)).thenReturn(response);

        mockMvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "alice@example.com",
                                  "password": "secret123"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("session_token=session-id")))
                .andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("HttpOnly")))
                .andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("Secure")))
                .andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("SameSite=Strict")))
                .andExpect(jsonPath("$.id").value("session-id"))
                .andExpect(jsonPath("$.ttl").value(120));
    }

    @Test
    void getCurrentSessionReadsSessionCookie() throws Exception {
        Session session = newSession();
        SessionResponse response = newResponse();

        when(sessionService.getCurrentSession("session-id")).thenReturn(session);
        when(sessionMapper.toResponse(session)).thenReturn(response);

        mockMvc.perform(get("/session/current")
                        .cookie(new Cookie("session_token", "session-id"))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("session-id"));
    }

    @Test
    void logoutInvalidatesSessionAndClearsCookie() throws Exception {
        mockMvc.perform(delete("/session/current")
                        .cookie(new Cookie("session_token", "session-id")))
                .andExpect(status().isNoContent())
                .andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("session_token=")))
                .andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("Max-Age=0")));

        verify(sessionService).logout("session-id");
    }

    private static Session newSession() {
        return new Session(null, 120, SessionState.ACTIVE);
    }

    private static SessionResponse newResponse() {
        return new SessionResponse(
                "session-id",
                120,
                LocalDateTime.of(2026, 5, 25, 10, 0),
                new SessionUserResponse(null, "Alice", "alice@example.com", UserRole.ADMIN)
        );
    }
}
