package com.costat.backoffice.auth;

import com.costat.backoffice.common.exceptions.InvalidSessionException;
import com.costat.backoffice.session.SessionService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.LocalDateTime;

@Component
public class SessionAuthFilter extends OncePerRequestFilter {

    private final SessionService sessionService;
    private final SessionCookieFactory sessionCookieFactory;

    public SessionAuthFilter(
            SessionService sessionService,
            SessionCookieFactory sessionCookieFactory
    ) {
        this.sessionService = sessionService;
        this.sessionCookieFactory = sessionCookieFactory;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();
        String method = request.getMethod();

        return "OPTIONS".equals(method)
                || ("POST".equals(method) && "/login".equals(path))
                || ("GET".equals(method) && "/session/current".equals(path))
                || ("DELETE".equals(method) && "/session/current".equals(path))
                || "/swagger-ui.html".equals(path)
                || path.startsWith("/swagger-ui")
                || path.startsWith("/v3/api-docs");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String sessionToken = sessionCookieFactory.readSessionToken(request);

        try {
            sessionService.getCurrentSession(sessionToken);
            filterChain.doFilter(request, response);
        } catch (InvalidSessionException exception) {
            writeUnauthorizedResponse(response);
        }
    }

    private void writeUnauthorizedResponse(HttpServletResponse response) throws IOException {
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setHeader(HttpHeaders.SET_COOKIE, sessionCookieFactory.clearSessionCookie().toString());
        response.getWriter().write("""
                {"timestamp":"%s","status":401,"error":"Unauthorized","message":"Invalid session","details":[]}
                """.formatted(LocalDateTime.now()));
    }
}
