package com.costat.backoffice.session;

import com.costat.backoffice.session.dto.SessionResponse;
import org.springframework.stereotype.Component;

@Component
public class SessionMapper {

    public SessionResponse toResponse(Session session) {
        return new SessionResponse(
                session.getId().toString(),
                session.getTtl(),
                session.getCreatedAt()
        );
    }
}
