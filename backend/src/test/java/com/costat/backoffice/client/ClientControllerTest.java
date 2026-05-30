package com.costat.backoffice.client;

import com.costat.backoffice.client.dto.ClientResponse;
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
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

@ExtendWith(MockitoExtension.class)
class ClientControllerTest {

    @Mock
    private ClientService clientService;

    @Mock
    private ClientMapper clientMapper;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = standaloneSetup(new ClientController(clientService, clientMapper))
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
                .build();
    }

    @Test
    void findAllReturnsPagedClientsAndPassesPageableThrough() throws Exception {
        Client client = newClient();
        ClientResponse response = new ClientResponse(
                client.getId(),
                client.getName(),
                client.getEmail(),
                client.getCreatedAt(),
                client.getUpdatedAt()
        );
        Page<Client> clients = new PageImpl<>(List.of(client), PageRequest.of(1, 5), 12);

        when(clientService.findAll(any(Pageable.class))).thenReturn(clients);
        when(clientMapper.toResponse(client)).thenReturn(response);

        mockMvc.perform(get("/clients")
                        .param("page", "1")
                        .param("size", "5")
                        .param("sort", "name,asc")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(client.getId().toString()))
                .andExpect(jsonPath("$.content[0].name").value("ACME"))
                .andExpect(jsonPath("$.number").value(1))
                .andExpect(jsonPath("$.size").value(5))
                .andExpect(jsonPath("$.totalElements").value(12))
                .andExpect(jsonPath("$.totalPages").value(3));

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(clientService).findAll(pageableCaptor.capture());
        assertThat(pageableCaptor.getValue().getPageNumber()).isEqualTo(1);
        assertThat(pageableCaptor.getValue().getPageSize()).isEqualTo(5);
        assertThat(pageableCaptor.getValue().getSort().getOrderFor("name").isAscending()).isTrue();
        verify(clientMapper).toResponse(client);
    }

    @Test
    void getByIdReturnsMappedClient() throws Exception {
        UUID id = UUID.randomUUID();
        Client client = newClient();
        ClientResponse response = new ClientResponse(
                id,
                client.getName(),
                client.getEmail(),
                client.getCreatedAt(),
                client.getUpdatedAt()
        );

        when(clientService.getById(id)).thenReturn(client);
        when(clientMapper.toResponse(client)).thenReturn(response);

        mockMvc.perform(get("/clients/{id}", id)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.name").value("ACME"));
    }

    private static Client newClient() {
        Client client = new Client("ACME", "billing@acme.test");
        try {
            var idField = Client.class.getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(client, UUID.randomUUID());

            var createdAtField = Client.class.getDeclaredField("createdAt");
            createdAtField.setAccessible(true);
            createdAtField.set(client, LocalDateTime.of(2026, 1, 1, 12, 0));

            var updatedAtField = Client.class.getDeclaredField("updatedAt");
            updatedAtField.setAccessible(true);
            updatedAtField.set(client, LocalDateTime.of(2026, 1, 1, 12, 30));
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
        return client;
    }
}
