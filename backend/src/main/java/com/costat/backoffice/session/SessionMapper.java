package com.costat.backoffice.session;

import com.costat.backoffice.session.dto.SessionResponse;
import com.costat.backoffice.session.dto.SessionUserResponse;
import com.costat.backoffice.user.User;
import org.springframework.stereotype.Component;

@Component
public class SessionMapper {

    public SessionResponse toResponse(Session session) {
        User user = session.getUser();

        return new SessionResponse(
                session.getId().toString(),
                session.getTtl(),
                session.getCreatedAt(),
                new SessionUserResponse(
                        user.getId(),
                        user.getName(),
                        user.getEmail(),
                        user.getRole()
                )
        );
    }
}
