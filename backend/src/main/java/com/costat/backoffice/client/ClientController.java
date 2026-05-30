package com.costat.backoffice.client;

import com.costat.backoffice.client.dto.ClientResponse;
import com.costat.backoffice.client.dto.CreateClientRequest;
import com.costat.backoffice.client.dto.UpdateClientRequest;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/clients")
public class ClientController {

    private final ClientService clientService;
    private final ClientMapper clientMapper;

    public ClientController(ClientService clientService, ClientMapper clientMapper) {
        this.clientService = clientService;
        this.clientMapper = clientMapper;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClientResponse createClient(
            @Valid
            @RequestBody CreateClientRequest request
    ) {
        Client client = clientService.createClient(request);

        return clientMapper.toResponse(client);
    }

    @GetMapping
    public Page<ClientResponse> findAll(
            // Expands pagination fields in the generated OpenAPI documentation.
            @ParameterObject Pageable pageable
    ) {
        return clientService.findAll(pageable)
                .map(clientMapper::toResponse);
    }

    @GetMapping("/{id}")
    public ClientResponse getById(
            @PathVariable UUID id
    ) {
        Client client = clientService.getById(id);

        return clientMapper.toResponse(client);
    }

    @GetMapping("/email/{email}")
    public ClientResponse getByEmail(
            @PathVariable String email
    ) {
        Client client = clientService.getByEmail(email);

        return clientMapper.toResponse(client);
    }

    @PutMapping("/{id}")
    public ClientResponse updateClient(
            @PathVariable UUID id,
            @Valid
            @RequestBody UpdateClientRequest request
    ) {
        Client client = clientService.updateClient(id, request);

        return clientMapper.toResponse(client);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteClient(
            @PathVariable UUID id
    ) {
        clientService.deleteClient(id);
    }
}
