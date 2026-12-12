package com.mindmapai.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withBadRequest;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mindmapai.config.ErgoProperties;
import com.mindmapai.dto.GeneratedMindMapPayload;
import com.mindmapai.exception.MindMapGenerationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.awscore.exception.AwsErrorDetails;
import software.amazon.awssdk.core.exception.SdkClientException;
import software.amazon.awssdk.services.bedrockruntime.BedrockRuntimeClient;
import software.amazon.awssdk.services.bedrockruntime.model.BedrockRuntimeException;
import software.amazon.awssdk.services.bedrockruntime.model.ContentBlock;
import software.amazon.awssdk.services.bedrockruntime.model.ConversationRole;
import software.amazon.awssdk.services.bedrockruntime.model.ConverseOutput;
import software.amazon.awssdk.services.bedrockruntime.model.ConverseRequest;
import software.amazon.awssdk.services.bedrockruntime.model.ConverseResponse;
import software.amazon.awssdk.services.bedrockruntime.model.Message;

class AmazonErgoServiceTest {

    private BedrockRuntimeClient bedrockRuntimeClient;
    private AwsCredentialsProvider credentialsProvider;
    private ErgoProperties properties;
    private MockRestServiceServer mockServer;
    private AmazonErgoService amazonErgoService;

    @BeforeEach
    void setUp() {
        bedrockRuntimeClient = mock(BedrockRuntimeClient.class);
        credentialsProvider =
                StaticCredentialsProvider.create(AwsBasicCredentials.create("test-key", "test-secret"));
        properties = new ErgoProperties();
        properties.setProvider("auto");
        properties.setModelId("global.amazon.ergo-1.0");
        properties.setRegion("us-east-1");
        properties.setMaxTokens(8192);
        properties.setTemperature(0.7f);

        RestClient.Builder builder = RestClient.builder();
        mockServer = MockRestServiceServer.bindTo(builder).build();

        amazonErgoService = new AmazonErgoService(
                bedrockRuntimeClient,
                credentialsProvider,
                properties,
                new ObjectMapper(),
                builder.build());
    }

    @Test
    void generateMindMapViaOpenRouterWhenApiKeyConfigured() {
        properties.getOpenrouter().setApiKey("sk-or-test-123");
        properties.getOpenrouter().setModelId("amazon/ergo-1.0");

        String responseBody = """
                {
                  "choices": [
                    {
                      "message": {
                        "role": "assistant",
                        "content": "{\\"topic\\":\\"Photosynthesis\\",\\"summary\\":\\"Energy conversion in plants.\\",\\"tree\\":{\\"id\\":\\"root\\",\\"label\\":\\"Photosynthesis\\",\\"type\\":\\"root\\",\\"description\\":\\"Core\\",\\"icon\\":\\"🌿\\",\\"color\\":\\"#10b981\\",\\"points\\":[\\"Chlorophyll\\"],\\"children\\":[]}}"
                      }
                    }
                  ]
                }
                """;

        mockServer.expect(requestTo("https://openrouter.ai/api/v1/chat/completions"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer sk-or-test-123"))
                .andRespond(withSuccess(responseBody, MediaType.APPLICATION_JSON));

        GeneratedMindMapPayload payload = amazonErgoService.generateMindMap("Photosynthesis");

        mockServer.verify();
        verifyNoInteractions(bedrockRuntimeClient);
        assertThat(payload.topic()).isEqualTo("Photosynthesis");
        assertThat(payload.tree().getLabel()).isEqualTo("Photosynthesis");
        assertThat(amazonErgoService.getActiveModelId()).isEqualTo("amazon/ergo-1.0");
    }

    @Test
    void generateMindMapViaOpenRouterSurfacesApiError() {
        properties.setProvider("openrouter");
        properties.getOpenrouter().setApiKey("sk-or-bad");

        mockServer.expect(requestTo("https://openrouter.ai/api/v1/chat/completions"))
                .andRespond(withBadRequest().body("""
                        {"error":{"message":"Invalid OpenRouter API key"}}
                        """).contentType(MediaType.APPLICATION_JSON));

        assertThatThrownBy(() -> amazonErgoService.generateMindMap("AI"))
                .isInstanceOf(MindMapGenerationException.class)
                .hasMessageContaining("Invalid OpenRouter API key");
    }

    @Test
    void generateMindMapViaLocalOllamaAutoDetectsPreferredModel() {
        AwsCredentialsProvider missingCreds = mock(AwsCredentialsProvider.class);
        when(missingCreds.resolveCredentials()).thenThrow(SdkClientException.create("No AWS credentials"));

        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer ollamaMock = MockRestServiceServer.bindTo(builder).build();
        AmazonErgoService ollamaService = new AmazonErgoService(
                bedrockRuntimeClient,
                missingCreds,
                properties,
                new ObjectMapper(),
                builder.build());

        String tagsResponse = """
                {"models":[{"name":"llama3.2:latest"},{"name":"llama3:latest"}]}
                """;
        String generateResponse = """
                {"response":"{\\"topic\\":\\"Data Structures\\",\\"summary\\":\\"Core data structures.\\",\\"tree\\":{\\"id\\":\\"root\\",\\"label\\":\\"Data Structures\\",\\"type\\":\\"root\\",\\"description\\":\\"Core\\",\\"icon\\":\\"🧠\\",\\"color\\":\\"#6366f1\\",\\"points\\":[\\"Arrays\\"],\\"children\\":[]}}"}
                """;

        ollamaMock.expect(requestTo("http://localhost:11434/api/tags"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(tagsResponse, MediaType.APPLICATION_JSON));
        ollamaMock.expect(requestTo("http://localhost:11434/api/tags"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(tagsResponse, MediaType.APPLICATION_JSON));
        ollamaMock.expect(requestTo("http://localhost:11434/api/generate"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess(generateResponse, MediaType.APPLICATION_JSON));

        GeneratedMindMapPayload payload = ollamaService.generateMindMap("Data Structures");

        ollamaMock.verify();
        verifyNoInteractions(bedrockRuntimeClient);
        assertThat(payload.topic()).isEqualTo("Data Structures");
        assertThat(payload.tree().getLabel()).isEqualTo("Data Structures");
    }

    @Test
    void generateMindMapParsesJsonAcrossBedrockReasoningAndFencedBlocks() {
        String json = """
                ```json
                {
                  "topic": "Quantum Computing",
                  "summary": "Overview of quantum computing concepts.",
                  "tree": {
                    "id": "root",
                    "label": "Quantum Computing",
                    "type": "root",
                    "description": "Core concept",
                    "icon": "⚛️",
                    "color": "#6366f1",
                    "points": ["Qubits", "Superposition"],
                    "children": [
                      {
                        "id": "branch1",
                        "label": "Qubits",
                        "type": "branch",
                        "description": "Quantum bits",
                        "icon": "📌",
                        "color": "#f59e0b",
                        "points": ["Point 1"],
                        "children": []
                      }
                    ]
                  }
                }
                ```
                """;

        ConverseResponse response = ConverseResponse.builder()
                .output(ConverseOutput.fromMessage(Message.builder()
                        .role(ConversationRole.ASSISTANT)
                        .content(
                                ContentBlock.fromReasoningContent(r -> r.reasoningText(t -> t.text("Thinking..."))),
                                ContentBlock.fromText(json))
                        .build()))
                .build();

        when(bedrockRuntimeClient.converse(any(ConverseRequest.class))).thenReturn(response);

        GeneratedMindMapPayload payload = amazonErgoService.generateMindMap("Quantum Computing");

        ArgumentCaptor<ConverseRequest> requestCaptor = ArgumentCaptor.forClass(ConverseRequest.class);
        verify(bedrockRuntimeClient).converse(requestCaptor.capture());

        ConverseRequest sent = requestCaptor.getValue();
        assertThat(sent.modelId()).isEqualTo("global.amazon.ergo-1.0");
        assertThat(sent.inferenceConfig().maxTokens()).isEqualTo(8192);
        assertThat(payload.topic()).isEqualTo("Quantum Computing");
        assertThat(payload.tree()).isNotNull();
        assertThat(payload.tree().getChildren()).hasSize(1);
    }

    @Test
    void generateMindMapThrowsHelpfulErrorOnBedrockFailure() {
        BedrockRuntimeException exception = (BedrockRuntimeException) BedrockRuntimeException.builder()
                .statusCode(403)
                .awsErrorDetails(AwsErrorDetails.builder()
                        .errorMessage("Access denied to inference profile global.amazon.ergo-1.0")
                        .build())
                .build();

        when(bedrockRuntimeClient.converse(any(ConverseRequest.class))).thenThrow(exception);

        assertThatThrownBy(() -> amazonErgoService.generateMindMap("Machine Learning"))
                .isInstanceOf(MindMapGenerationException.class)
                .hasMessageContaining("Amazon Ergo (Bedrock) request failed");
    }

    @Test
    void generateMindMapFailsClearlyWhenNoProviderIsAvailable() {
        AwsCredentialsProvider missingCreds = mock(AwsCredentialsProvider.class);
        when(missingCreds.resolveCredentials()).thenThrow(SdkClientException.create("No AWS credentials"));
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer ollamaDownMock = MockRestServiceServer.bindTo(builder).build();
        ollamaDownMock.expect(requestTo("http://localhost:11434/api/tags"))
                .andRespond(withBadRequest());

        AmazonErgoService unconfigured = new AmazonErgoService(
                bedrockRuntimeClient,
                missingCreds,
                properties,
                new ObjectMapper(),
                builder.build());

        assertThatThrownBy(() -> unconfigured.generateMindMap("Topic"))
                .isInstanceOf(MindMapGenerationException.class)
                .hasMessageContaining("OPENROUTER_API_KEY");
    }

    @Test
    void parseMindMapJsonThrowsOnMalformedOutput() {
        assertThatThrownBy(() -> amazonErgoService.parseMindMapJson("not json at all", "Topic"))
                .isInstanceOf(MindMapGenerationException.class)
                .hasMessageContaining("Could not extract JSON");
    }
}
