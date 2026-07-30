package com.wealthmanager.adapter.rest;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.wealthmanager.adapter.rest.error.GlobalExceptionHandler;
import com.wealthmanager.adapter.rest.mapper.UserDtoMapperImpl;
import com.wealthmanager.application.UserService;
import com.wealthmanager.application.exception.ConflictException;
import com.wealthmanager.application.exception.NotFoundException;
import com.wealthmanager.domain.User;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(UserController.class)
@Import({GlobalExceptionHandler.class, UserDtoMapperImpl.class})
class UserControllerTest {

    private static final Instant NOW = Instant.parse("2026-01-15T09:00:00Z");

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @Test
    void shouldCreateUser() throws Exception {
        when(userService.createUser("alice@example.com", "Alice"))
                .thenReturn(new User(1L, "alice@example.com", "Alice", NOW, NOW));

        mockMvc.perform(post("/api/v1/users")
                        .contentType("application/json")
                        .content("{\"email\":\"alice@example.com\",\"displayName\":\"Alice\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.email").value("alice@example.com"));
    }

    @Test
    void shouldRejectCreateUserWithInvalidEmail() throws Exception {
        mockMvc.perform(post("/api/v1/users")
                        .contentType("application/json")
                        .content("{\"email\":\"not-an-email\",\"displayName\":\"Alice\"}"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.errorCode").value("WM-422"));
    }

    @Test
    void shouldReturnConflictWhenEmailAlreadyTaken() throws Exception {
        when(userService.createUser("alice@example.com", "Alice"))
                .thenThrow(new ConflictException("User already exists with email: alice@example.com"));

        mockMvc.perform(post("/api/v1/users")
                        .contentType("application/json")
                        .content("{\"email\":\"alice@example.com\",\"displayName\":\"Alice\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value("WM-409"));
    }

    @Test
    void shouldGetUserByEmail() throws Exception {
        when(userService.getUserByEmail("alice@example.com"))
                .thenReturn(new User(1L, "alice@example.com", "Alice", NOW, NOW));

        mockMvc.perform(get("/api/v1/users").param("email", "alice@example.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.email").value("alice@example.com"));
    }

    @Test
    void shouldReturnNotFoundWhenUserMissing() throws Exception {
        when(userService.getUserByEmail("missing@example.com"))
                .thenThrow(new NotFoundException("User not found: missing@example.com"));

        mockMvc.perform(get("/api/v1/users").param("email", "missing@example.com"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("WM-404"));
    }
}
