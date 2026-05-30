package com.costat.backoffice.auth;

import com.costat.backoffice.common.exceptions.InvalidSessionException;
import com.costat.backoffice.session.AuthenticatedSession;
import com.costat.backoffice.session.SessionService;
import com.costat.backoffice.user.UserRole;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jspecify.annotations.NonNull;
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
    public static final String CURRENT_SESSION_ATTRIBUTE = "currentSession";

    public SessionAuthFilter(
            SessionService sessionService,
            SessionCookieFactory sessionCookieFactory
    ) {
        this.sessionService = sessionService;
        this.sessionCookieFactory = sessionCookieFactory;
    }

    // Overrides the framework filter bypass decision.
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();
        String method = request.getMethod();

        return "OPTIONS".equals(method)
                || ("POST".equals(method) && "/login".equals(path))
                || "/swagger-ui.html".equals(path)
                || path.startsWith("/swagger-ui")
                || path.startsWith("/v3/api-docs");
    }

    // Overrides the framework request filtering hook.
    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {
        String sessionToken = sessionCookieFactory.readSessionToken(request);

        try {
            AuthenticatedSession session = sessionService.getAuthenticatedSession(sessionToken);
            request.setAttribute(CURRENT_SESSION_ATTRIBUTE, session);

            if (!canAccess(request, session)) {
                writeForbiddenResponse(response);
                return;
            }

            filterChain.doFilter(request, response);
        } catch (InvalidSessionException exception) {
            writeUnauthorizedResponse(response);
        }
    }

    private boolean canAccess(HttpServletRequest request, AuthenticatedSession session) {
        if ("GET".equals(request.getMethod())) {
            return true;
        }

        if ("DELETE".equals(request.getMethod()) && "/session/current".equals(request.getServletPath())) {
            return true;
        }

        return UserRole.ADMIN.equals(session.userRole());
    }

    private void writeUnauthorizedResponse(HttpServletResponse response) throws IOException {
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setHeader(HttpHeaders.SET_COOKIE, sessionCookieFactory.clearSessionCookie().toString());
        response.getWriter().write("""
                {"timestamp":"%s","status":401,"error":"Unauthorized","message":"Invalid session","details":[]}
                """.formatted(LocalDateTime.now()));
    }

    private void writeForbiddenResponse(HttpServletResponse response) throws IOException {
        response.setStatus(HttpStatus.FORBIDDEN.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write("""
                {"timestamp":"%s","status":403,"error":"Forbidden","message":"Insufficient permissions","details":[]}
                """.formatted(LocalDateTime.now()));
    }
}
