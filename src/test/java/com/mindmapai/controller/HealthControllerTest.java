package com.mindmapai.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.mindmapai.service.AmazonErgoService;
import java.util.Map;
import org.bson.Document;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(HealthController.class)
class HealthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AmazonErgoService amazonErgoService;

    @MockitoBean
    private MongoTemplate mongoTemplate;

    @Test
    void healthReturnsOk() throws Exception {
        mockMvc.perform(get("/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ok"));
    }

    @Test
    void debugReturnsErgoAndMongoStatus() throws Exception {
        when(amazonErgoService.getDiagnostics()).thenReturn(Map.of(
                "provider", "Amazon Bedrock (Amazon Ergo)",
                "modelId", "global.amazon.ergo-1.0",
                "region", "us-east-1",
                "credentials", "configured"));
        when(mongoTemplate.executeCommand(any(Document.class))).thenReturn(new Document("ok", 1.0));

        mockMvc.perform(get("/api/debug"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.provider").value("Amazon Bedrock (Amazon Ergo)"))
                .andExpect(jsonPath("$.modelId").value("global.amazon.ergo-1.0"))
                .andExpect(jsonPath("$.mongodb").value("connected"));
    }
}
