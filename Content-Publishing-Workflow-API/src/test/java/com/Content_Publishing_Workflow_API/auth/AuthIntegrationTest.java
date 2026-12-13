package com.Content_Publishing_Workflow_API.auth;

import com.Content_Publishing_Workflow_API.dto.LoginRequest;
import com.Content_Publishing_Workflow_API.dto.RegisterRequest;
import com.Content_Publishing_Workflow_API.model.Role;
import com.Content_Publishing_Workflow_API.model.User;
import com.Content_Publishing_Workflow_API.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AuthIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void cleanDatabase() {
        userRepository.deleteAll();
    }

    @Test
    void registerCreatesUserWithBcryptHashAndReturnsJwt() throws Exception {
        var request = new RegisterRequest("Asha", "Asha@Example.com", "StrongPassword123", Role.AUTHOR);

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.token").isNotEmpty())
            .andExpect(jsonPath("$.name").value("Asha"))
            .andExpect(jsonPath("$.email").value("asha@example.com"))
            .andExpect(jsonPath("$.role").value("AUTHOR"))
            .andExpect(jsonPath("$.password").doesNotExist());

        User saved = userRepository.findByEmail("asha@example.com").orElseThrow();
        assertThat(saved.getPassword()).isNotEqualTo("StrongPassword123");
        assertThat(passwordEncoder.matches("StrongPassword123", saved.getPassword())).isTrue();
    }

    @Test
    void registerRejectsDuplicateEmailCaseInsensitively() throws Exception {
        var first = new RegisterRequest("Asha", "asha@example.com", "StrongPassword123", Role.AUTHOR);
        var duplicate = new RegisterRequest("Asha Two", "ASHA@example.com", "StrongPassword123", Role.EDITOR);

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(first)))
            .andExpect(status().isCreated());

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(duplicate)))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.status").value(409))
            .andExpect(jsonPath("$.message").value("Email already registered"));
    }

    @Test
    void loginReturnsJwtForValidCredentialsAndRejectsInvalidPassword() throws Exception {
        var register = new RegisterRequest("Asha", "asha@example.com", "StrongPassword123", Role.AUTHOR);
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(register)))
            .andExpect(status().isCreated());

        var validLogin = new LoginRequest("asha@example.com", "StrongPassword123");
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validLogin)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.token").isNotEmpty())
            .andExpect(jsonPath("$.role").value("AUTHOR"));

        var invalidLogin = new LoginRequest("asha@example.com", "WrongPassword123");
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidLogin)))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void registerRejectsInvalidInputWith400() throws Exception {
        var invalid = new RegisterRequest("", "not-an-email", "short", Role.AUTHOR);

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalid)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void protectedEndpointRejectsMissingAndInvalidJwtWith401() throws Exception {
        mockMvc.perform(get("/api/author/contents/my"))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.status").value(401));

        mockMvc.perform(get("/api/author/contents/my")
                .header("Authorization", "Bearer invalid.jwt.token"))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.status").value(401));
    }
}
