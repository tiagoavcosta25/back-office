package com.costat.backoffice.client;

import com.costat.backoffice.client.dto.CreateClientRequest;
import com.costat.backoffice.client.dto.UpdateClientRequest;
import com.costat.backoffice.common.exceptions.DuplicateResourceException;
import com.costat.backoffice.common.exceptions.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class ClientService {

    private final ClientRepository clientRepository;

    public ClientService(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    @Transactional
    public Client createClient(CreateClientRequest request) {
        if (clientRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("Email already exists");
        }

        return clientRepository.save(new Client(request.name(), request.email()));
    }

    @Transactional(readOnly = true)
    public Page<Client> findAll(Pageable pageable) {
        return clientRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Client getById(UUID id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client with id " + id + " not found!"));
    }

    @Transactional(readOnly = true)
    public Client getByEmail(String email) {
        return clientRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Client with email " + email + " not found!"));
    }

    @Transactional
    public Client updateClient(UUID id, UpdateClientRequest request) {
        Client client = getById(id);

        clientRepository.findByEmail(request.email())
                .filter(existingClient -> !existingClient.getId().equals(id))
                .ifPresent(existingClient -> {
                    throw new DuplicateResourceException("Email already exists");
                });

        client.changeName(request.name());
        client.changeEmail(request.email());

        return client;
    }

    @Transactional
    public void deleteClient(UUID id) {
        Client client = getById(id);
        clientRepository.delete(client);
    }
}
