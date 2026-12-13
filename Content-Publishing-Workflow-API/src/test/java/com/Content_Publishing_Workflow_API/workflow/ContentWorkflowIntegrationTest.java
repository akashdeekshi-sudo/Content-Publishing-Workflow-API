package com.Content_Publishing_Workflow_API.workflow;

import com.Content_Publishing_Workflow_API.dto.AuthResponse;
import com.Content_Publishing_Workflow_API.dto.ContentRequest;
import com.Content_Publishing_Workflow_API.dto.ContentResponse;
import com.Content_Publishing_Workflow_API.dto.RegisterRequest;
import com.Content_Publishing_Workflow_API.dto.RejectRequest;
import com.Content_Publishing_Workflow_API.model.Content;
import com.Content_Publishing_Workflow_API.model.ContentStatus;
import com.Content_Publishing_Workflow_API.model.Role;
import com.Content_Publishing_Workflow_API.repository.ContentRepository;
import com.Content_Publishing_Workflow_API.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ContentWorkflowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ContentRepository contentRepository;

    private AuthResponse authorOne;
    private AuthResponse authorTwo;
    private AuthResponse editor;

    @BeforeEach
    void setupUsers() throws Exception {
        contentRepository.deleteAll();
        userRepository.deleteAll();

        authorOne = registerUser("Asha", "asha@example.com", Role.AUTHOR);
        authorTwo = registerUser("Vikram", "vikram@example.com", Role.AUTHOR);
        editor = registerUser("Meera", "meera@example.com", Role.EDITOR);
    }

    @Test
    void fullPublishWorkflowAndPublishedContentImmutability() throws Exception {
        // 1. Author creates a draft
        MvcResult createResult = mockMvc.perform(post("/api/author/contents")
                .header("Authorization", bearer(authorOne))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new ContentRequest("Tech Trends", "Initial body"))))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.status").value("DRAFT"))
            .andExpect(jsonPath("$.authorId").value(authorOne.id()))
            .andReturn();

        ContentResponse created = objectMapper.readValue(
            createResult.getResponse().getContentAsString(), ContentResponse.class);

        // 2. Author views own list and single content
        mockMvc.perform(get("/api/author/contents/my")
                .header("Authorization", bearer(authorOne)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].id").value(created.id()))
            .andExpect(jsonPath("$[0].status").value("DRAFT"));

        // 3. Author edits draft
        mockMvc.perform(put("/api/author/contents/" + created.id())
                .header("Authorization", bearer(authorOne))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new ContentRequest("Updated Tech Trends", "Revised body"))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.title").value("Updated Tech Trends"))
            .andExpect(jsonPath("$.body").value("Revised body"))
            .andExpect(jsonPath("$.status").value("DRAFT"));

        // 4. Author submits draft
        mockMvc.perform(post("/api/author/contents/" + created.id() + "/submit")
                .header("Authorization", bearer(authorOne)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("SUBMITTED"));

        // 5. Author cannot edit submitted content
        mockMvc.perform(put("/api/author/contents/" + created.id())
                .header("Authorization", bearer(authorOne))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new ContentRequest("Tamper", "Tamper"))))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.message").value("Only draft content can be edited"));

        // 6. Editor sees submission in queue and publishes it
        mockMvc.perform(get("/api/editor/submissions")
                .header("Authorization", bearer(editor)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].id").value(created.id()));

        mockMvc.perform(post("/api/editor/contents/" + created.id() + "/publish")
                .header("Authorization", bearer(editor)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("PUBLISHED"))
            .andExpect(jsonPath("$.editorId").value(editor.id()))
            .andExpect(jsonPath("$.publishedAt").isNotEmpty());

        // 7. Editor queue is now empty
        mockMvc.perform(get("/api/editor/submissions")
                .header("Authorization", bearer(editor)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(0));

        // 8. Author sees PUBLISHED status dynamically from DB
        mockMvc.perform(get("/api/author/contents/" + created.id())
                .header("Authorization", bearer(authorOne)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("PUBLISHED"));

        // 9. CRITICAL: Direct PUT on PUBLISHED content is rejected with 409 and MongoDB doc is unchanged
        mockMvc.perform(put("/api/author/contents/" + created.id())
                .header("Authorization", bearer(authorOne))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new ContentRequest("Hacked Title", "Hacked Body"))))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.status").value(409))
            .andExpect(jsonPath("$.message").value("Published content cannot be edited"));

        Content persisted = contentRepository.findById(created.id()).orElseThrow();
        assertThat(persisted.getStatus()).isEqualTo(ContentStatus.PUBLISHED);
        assertThat(persisted.getTitle()).isEqualTo("Updated Tech Trends");
        assertThat(persisted.getBody()).isEqualTo("Revised body");
    }

    @Test
    void rejectWorkflowStoresReasonAndBlocksFurtherEditsOrReTransitions() throws Exception {
        ContentResponse draft = createDraft(authorOne, "Draft Two", "Body Two");

        mockMvc.perform(post("/api/author/contents/" + draft.id() + "/submit")
                .header("Authorization", bearer(authorOne)))
            .andExpect(status().isOk());

        mockMvc.perform(post("/api/editor/contents/" + draft.id() + "/reject")
                .header("Authorization", bearer(editor))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new RejectRequest("Please revise the supporting details."))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("REJECTED"))
            .andExpect(jsonPath("$.editorId").value(editor.id()))
            .andExpect(jsonPath("$.rejectionReason").value("Please revise the supporting details."));

        mockMvc.perform(get("/api/author/contents/my")
                .header("Authorization", bearer(authorOne)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].status").value("REJECTED"))
            .andExpect(jsonPath("$[0].rejectionReason").value("Please revise the supporting details."));

        mockMvc.perform(post("/api/editor/contents/" + draft.id() + "/publish")
                .header("Authorization", bearer(editor)))
            .andExpect(status().isConflict());

        mockMvc.perform(put("/api/author/contents/" + draft.id())
                .header("Authorization", bearer(authorOne))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new ContentRequest("Edit Rejected", "Body"))))
            .andExpect(status().isConflict());
    }

    @Test
    void roleBasedAccessControlAndOwnershipAreEnforced() throws Exception {
        ContentResponse draft = createDraft(authorOne, "Asha Draft", "Secret draft");

        // AUTHOR cannot call editor endpoints
        mockMvc.perform(get("/api/editor/submissions")
                .header("Authorization", bearer(authorOne)))
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.status").value(403));

        mockMvc.perform(post("/api/editor/contents/" + draft.id() + "/publish")
                .header("Authorization", bearer(authorOne)))
            .andExpect(status().isForbidden());

        // EDITOR cannot call author endpoints
        mockMvc.perform(post("/api/author/contents")
                .header("Authorization", bearer(editor))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new ContentRequest("Editor Draft", "Body"))))
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.status").value(403));

        // Another author cannot view, edit, or submit Asha's content
        mockMvc.perform(get("/api/author/contents/" + draft.id())
                .header("Authorization", bearer(authorTwo)))
            .andExpect(status().isNotFound());

        mockMvc.perform(put("/api/author/contents/" + draft.id())
                .header("Authorization", bearer(authorTwo))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new ContentRequest("Steal", "Steal"))))
            .andExpect(status().isNotFound());

        mockMvc.perform(post("/api/author/contents/" + draft.id() + "/submit")
                .header("Authorization", bearer(authorTwo)))
            .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/author/contents/my")
                .header("Authorization", bearer(authorTwo)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void invalidTransitionsAndValidationReturnExpectedErrorCodes() throws Exception {
        ContentResponse draft = createDraft(authorOne, "Validation Draft", "Body");

        // Cannot publish or reject a DRAFT directly
        mockMvc.perform(post("/api/editor/contents/" + draft.id() + "/publish")
                .header("Authorization", bearer(editor)))
            .andExpect(status().isConflict());

        mockMvc.perform(post("/api/editor/contents/" + draft.id() + "/reject")
                .header("Authorization", bearer(editor))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new RejectRequest("Not submitted yet"))))
            .andExpect(status().isConflict());

        // Blank content request returns 400
        mockMvc.perform(post("/api/author/contents")
                .header("Authorization", bearer(authorOne))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new ContentRequest("", ""))))
            .andExpect(status().isBadRequest());

        // Submit once succeeds, second submit returns 409
        mockMvc.perform(post("/api/author/contents/" + draft.id() + "/submit")
                .header("Authorization", bearer(authorOne)))
            .andExpect(status().isOk());

        mockMvc.perform(post("/api/author/contents/" + draft.id() + "/submit")
                .header("Authorization", bearer(authorOne)))
            .andExpect(status().isConflict());

        // Blank rejection reason returns 400
        mockMvc.perform(post("/api/editor/contents/" + draft.id() + "/reject")
                .header("Authorization", bearer(editor))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new RejectRequest("   "))))
            .andExpect(status().isBadRequest());
    }

    private AuthResponse registerUser(String name, String email, Role role) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new RegisterRequest(name, email, "StrongPassword123", role))))
            .andExpect(status().isCreated())
            .andReturn();
        return objectMapper.readValue(result.getResponse().getContentAsString(), AuthResponse.class);
    }

    private ContentResponse createDraft(AuthResponse author, String title, String body) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/author/contents")
                .header("Authorization", bearer(author))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new ContentRequest(title, body))))
            .andExpect(status().isCreated())
            .andReturn();
        return objectMapper.readValue(result.getResponse().getContentAsString(), ContentResponse.class);
    }

    private String bearer(AuthResponse auth) {
        return "Bearer " + auth.token();
    }
}
