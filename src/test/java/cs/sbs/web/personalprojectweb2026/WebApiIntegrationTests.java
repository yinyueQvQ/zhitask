package cs.sbs.web.personalprojectweb2026;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class WebApiIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String authToken;

    @BeforeEach
    void login() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"username":"demo","password":"demo123"}
                                """))
                .andExpect(status().is2xxSuccessful())
                .andReturn();
        JsonNode data = assertUnifiedSuccessEnvelope(result).path("data");
        authToken = data.path("token").asText();
        assertThat(authToken).isNotBlank();
    }

    @Test
    void shouldCreateTaskWithUnifiedResponse() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/tasks")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(validTaskRequest("create"))))
                .andExpect(status().is2xxSuccessful())
                .andReturn();

        JsonNode data = assertUnifiedSuccessEnvelope(result).path("data");
        assertThat(data.path("id").isMissingNode()).isFalse();
        assertThat(data.path("title").asText()).contains("create");
    }

    @Test
    void shouldRejectInvalidTaskRequest() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/tasks")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"title":"","description":""}
                                """))
                .andReturn();

        assertUnifiedErrorEnvelope(result);
    }

    @Test
    void shouldUploadAndDownloadFile() throws Exception {
        byte[] content = "sample upload".getBytes(StandardCharsets.UTF_8);
        MockMultipartFile file = new MockMultipartFile(
                "file", "sample.txt", "text/plain", content);

        MvcResult uploadResult = mockMvc.perform(multipart("/api/files")
                        .file(file)
                        .header("Authorization", "Bearer " + authToken))
                .andExpect(status().is2xxSuccessful())
                .andReturn();

        JsonNode uploadData = assertUnifiedSuccessEnvelope(uploadResult).path("data");
        String fileId = uploadData.path("fileId").asText();
        assertThat(fileId).isNotBlank();

        MvcResult downloadResult = mockMvc.perform(get("/api/files/{fileId}", fileId)
                        .header("Authorization", "Bearer " + authToken))
                .andExpect(status().is2xxSuccessful())
                .andReturn();

        assertThat(downloadResult.getResponse().getHeader("Content-Disposition")).contains("attachment");
        assertThat(downloadResult.getResponse().getContentAsByteArray()).isEqualTo(content);
    }

    @Test
    void shouldAssociateAttachmentWithTask() throws Exception {
        String fileId = uploadSampleFile();
        JsonNode createBody = objectMapper.createObjectNode()
                .put("title", "task-with-file-" + UUID.randomUUID())
                .put("description", "with attachment")
                .put("attachmentFileId", fileId);

        MvcResult result = mockMvc.perform(post("/api/tasks")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(createBody)))
                .andExpect(status().is2xxSuccessful())
                .andReturn();

        JsonNode data = assertUnifiedSuccessEnvelope(result).path("data");
        assertThat(data.path("attachmentFileId").asText()).isEqualTo(fileId);
    }

    @Test
    void shouldReturnUnifiedErrorForMalformedJson() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/tasks")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(APPLICATION_JSON)
                        .content("{\"title\":"))
                .andReturn();

        assertUnifiedErrorEnvelope(result);
    }

    @Test
    void shouldDeleteTask() throws Exception {
        long id = createTaskAndReturnId("delete");

        mockMvc.perform(delete("/api/tasks/{id}", id)
                        .header("Authorization", "Bearer " + authToken))
                .andExpect(status().is2xxSuccessful());

        MvcResult queryAfterDelete = mockMvc.perform(get("/api/tasks/{id}", id)
                        .header("Authorization", "Bearer " + authToken))
                .andReturn();

        assertUnifiedErrorEnvelope(queryAfterDelete);
    }

    private String uploadSampleFile() throws Exception {
        byte[] content = "attachment".getBytes(StandardCharsets.UTF_8);
        MockMultipartFile file = new MockMultipartFile("file", "attach.txt", "text/plain", content);
        MvcResult result = mockMvc.perform(multipart("/api/files")
                        .file(file)
                        .header("Authorization", "Bearer " + authToken))
                .andExpect(status().is2xxSuccessful())
                .andReturn();
        return assertUnifiedSuccessEnvelope(result).path("data").path("fileId").asText();
    }

    private long createTaskAndReturnId(String scenario) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/tasks")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(validTaskRequest(scenario))))
                .andExpect(status().is2xxSuccessful())
                .andReturn();
        return assertUnifiedSuccessEnvelope(result).path("data").path("id").asLong();
    }

    private JsonNode validTaskRequest(String scenario) {
        String unique = scenario + "-" + UUID.randomUUID();
        return objectMapper.createObjectNode()
                .put("title", "task-" + unique)
                .put("description", "description for " + unique);
    }

    private JsonNode assertUnifiedSuccessEnvelope(MvcResult result) throws Exception {
        assertThat(result.getResponse().getStatus()).isBetween(200, 299);
        JsonNode root = assertUnifiedEnvelope(result);
        assertThat(root.path("data").isMissingNode()).isFalse();
        return root;
    }

    private JsonNode assertUnifiedErrorEnvelope(MvcResult result) throws Exception {
        assertThat(result.getResponse().getStatus()).isLessThan(500);
        JsonNode root = assertUnifiedEnvelope(result);
        assertThat(root.path("message").asText()).isNotBlank();
        if (root.path("code").canConvertToInt()) {
            assertThat(root.path("code").asInt()).isNotEqualTo(0);
        }
        return root;
    }

    private JsonNode assertUnifiedEnvelope(MvcResult result) throws Exception {
        assertThat(result.getResponse().getContentType()).contains("application/json");
        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
        assertThat(root.has("code")).isTrue();
        assertThat(root.has("message")).isTrue();
        assertThat(root.has("timestamp")).isTrue();
        assertThat(root.has("data")).isTrue();
        return root;
    }
}
