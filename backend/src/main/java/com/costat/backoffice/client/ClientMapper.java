package com.costat.backoffice.client;

import com.costat.backoffice.client.dto.ClientResponse;
import org.springframework.stereotype.Component;

@Component
public class ClientMapper {

    public ClientResponse toResponse(Client client) {
        return new ClientResponse(
                client.getId(),
                client.getName(),
                client.getEmail(),
                client.getCreatedAt(),
                client.getUpdatedAt()
        );
    }
}
