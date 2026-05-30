package com.costat.backoffice.client;

import com.costat.backoffice.client.dto.CreateClientRequest;
import com.costat.backoffice.client.dto.UpdateClientRequest;
import com.costat.backoffice.common.exceptions.DuplicateResourceException;
import com.costat.backoffice.common.exceptions.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClientServiceTest {

    @Mock
    private ClientRepository clientRepository;

    private ClientService clientService;

    @BeforeEach
    void setUp() {
        clientService = new ClientService(clientRepository);
    }

    @Test
    void createClientSavesClient() {
        CreateClientRequest request = new CreateClientRequest("ACME", "billing@acme.test");

        when(clientRepository.existsByEmail("billing@acme.test")).thenReturn(false);
        when(clientRepository.save(any(Client.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Client result = clientService.createClient(request);

        ArgumentCaptor<Client> clientCaptor = ArgumentCaptor.forClass(Client.class);
        verify(clientRepository).save(clientCaptor.capture());
        assertThat(result).isSameAs(clientCaptor.getValue());
        assertThat(result.getName()).isEqualTo("ACME");
        assertThat(result.getEmail()).isEqualTo("billing@acme.test");
    }

    @Test
    void createClientRejectsDuplicateEmail() {
        CreateClientRequest request = new CreateClientRequest("ACME", "billing@acme.test");

        when(clientRepository.existsByEmail("billing@acme.test")).thenReturn(true);

        assertThatThrownBy(() -> clientService.createClient(request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessage("Email already exists");

        verify(clientRepository, never()).save(any());
    }

    @Test
    void findAllDelegatesPageableToRepository() {
        Pageable pageable = PageRequest.of(2, 25);
        Page<Client> page = new PageImpl<>(List.of(newClient("ACME", "billing@acme.test")), pageable, 1);

        when(clientRepository.findAll(pageable)).thenReturn(page);

        Page<Client> result = clientService.findAll(pageable);

        assertThat(result).isSameAs(page);
        verify(clientRepository).findAll(pageable);
    }

    @Test
    void getByIdReturnsClient() {
        UUID id = UUID.randomUUID();
        Client client = newClient("ACME", "billing@acme.test");

        when(clientRepository.findById(id)).thenReturn(Optional.of(client));

        Client result = clientService.getById(id);

        assertThat(result).isSameAs(client);
        verify(clientRepository).findById(id);
    }

    @Test
    void getByIdThrowsWhenMissing() {
        UUID id = UUID.randomUUID();

        when(clientRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> clientService.getById(id))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Client with id " + id + " not found!");
    }

    @Test
    void updateClientAppliesChangesOnManagedEntity() {
        UUID id = UUID.randomUUID();
        Client client = newClient("ACME", "billing@acme.test");
        UpdateClientRequest request = new UpdateClientRequest("ACME Updated", "accounts@acme.test");

        when(clientRepository.findById(id)).thenReturn(Optional.of(client));
        when(clientRepository.findByEmail("accounts@acme.test")).thenReturn(Optional.empty());

        Client result = clientService.updateClient(id, request);

        assertThat(result.getName()).isEqualTo("ACME Updated");
        assertThat(result.getEmail()).isEqualTo("accounts@acme.test");
    }

    @Test
    void updateClientRejectsDuplicateEmail() {
        UUID id = UUID.randomUUID();
        Client client = newClientWithId(id, "ACME", "billing@acme.test");
        Client existingClient = newClientWithId(UUID.randomUUID(), "Other", "accounts@acme.test");
        UpdateClientRequest request = new UpdateClientRequest("ACME Updated", "accounts@acme.test");

        when(clientRepository.findById(id)).thenReturn(Optional.of(client));
        when(clientRepository.findByEmail("accounts@acme.test")).thenReturn(Optional.of(existingClient));

        assertThatThrownBy(() -> clientService.updateClient(id, request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessage("Email already exists");
    }

    @Test
    void deleteClientDeletesResolvedEntity() {
        UUID id = UUID.randomUUID();
        Client client = newClient("ACME", "billing@acme.test");

        when(clientRepository.findById(id)).thenReturn(Optional.of(client));

        clientService.deleteClient(id);

        verify(clientRepository).delete(client);
    }

    private static Client newClient(String name, String email) {
        return new Client(name, email);
    }

    private static Client newClientWithId(UUID id, String name, String email) {
        Client client = newClient(name, email);
        try {
            var idField = Client.class.getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(client, id);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }

        return client;
    }
}
