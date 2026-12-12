package com.mindmapai.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mindmapai.config.ErgoProperties;
import com.mindmapai.dto.GeneratedMindMapPayload;
import com.mindmapai.exception.MindMapGenerationException;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider;
import software.amazon.awssdk.core.exception.SdkClientException;
import software.amazon.awssdk.services.bedrockruntime.BedrockRuntimeClient;
import software.amazon.awssdk.services.bedrockruntime.model.BedrockRuntimeException;
import software.amazon.awssdk.services.bedrockruntime.model.ContentBlock;
import software.amazon.awssdk.services.bedrockruntime.model.ConversationRole;
import software.amazon.awssdk.services.bedrockruntime.model.ConverseRequest;
import software.amazon.awssdk.services.bedrockruntime.model.ConverseResponse;
import software.amazon.awssdk.services.bedrockruntime.model.InferenceConfiguration;
import software.amazon.awssdk.services.bedrockruntime.model.Message;
import software.amazon.awssdk.services.bedrockruntime.model.SystemContentBlock;

/**
 * Generates structured educational mind maps using Amazon Ergo (OpenRouter or Amazon Bedrock)
 * or a local Ollama instance.
 */
@Service
public class AmazonErgoService {

    private static final Logger log = LoggerFactory.getLogger(AmazonErgoService.class);

    private static final List<String> PREFERRED_OLLAMA_MODELS = List.of(
            "llama3", "llama3:latest", "llama3.2", "llama3.2:latest",
            "llama3.1", "llama3.1:latest", "llama3:8b", "llama3.2:3b",
            "llama3.1:8b", "llama3.2:1b");

    private static final String SYSTEM_PROMPT = """
            You are an expert educator and mind map creator.
            Always respond with ONLY a single valid JSON object matching the requested schema.
            Do not include markdown code fences, prose explanations, or extra text outside the JSON object.
            """;

    public enum Provider {
        OPENROUTER,
        BEDROCK,
        OLLAMA
    }

    private final BedrockRuntimeClient bedrockRuntimeClient;
    private final AwsCredentialsProvider credentialsProvider;
    private final ErgoProperties properties;
    private final ObjectMapper objectMapper;
    private final RestClient restClient;

    @Autowired
    public AmazonErgoService(
            BedrockRuntimeClient bedrockRuntimeClient,
            AwsCredentialsProvider credentialsProvider,
            ErgoProperties properties,
            ObjectMapper objectMapper,
            RestClient.Builder restClientBuilder) {
        this.bedrockRuntimeClient = bedrockRuntimeClient;
        this.credentialsProvider = credentialsProvider;
        this.properties = properties;
        this.objectMapper = objectMapper;
        this.restClient = configureRestClient(restClientBuilder, properties);
    }

    AmazonErgoService(
            BedrockRuntimeClient bedrockRuntimeClient,
            AwsCredentialsProvider credentialsProvider,
            ErgoProperties properties,
            ObjectMapper objectMapper,
            RestClient restClient) {
        this.bedrockRuntimeClient = bedrockRuntimeClient;
        this.credentialsProvider = credentialsProvider;
        this.properties = properties;
        this.objectMapper = objectMapper;
        this.restClient = restClient;
    }

    private static RestClient configureRestClient(RestClient.Builder builder, ErgoProperties properties) {
        Duration timeout = Duration.ofSeconds(Math.max(10, properties.getTimeoutSeconds()));
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(timeout);
        return builder.requestFactory(requestFactory).build();
    }

    /**
     * Invokes the active AI provider (OpenRouter, Amazon Bedrock, or local Ollama) to generate a mind map.
     */
    public GeneratedMindMapPayload generateMindMap(String topic) {
        Provider activeProvider = resolveProvider();
        String rawText = switch (activeProvider) {
            case OPENROUTER -> invokeOpenRouter(topic);
            case BEDROCK -> invokeBedrock(topic);
            case OLLAMA -> invokeOllama(topic);
        };

        if (!StringUtils.hasText(rawText)) {
            throw new MindMapGenerationException("Empty response received from " + activeProvider);
        }

        return parseMindMapJson(rawText, topic);
    }

    /**
     * Returns the model identifier for whichever provider is currently active.
     */
    public String getActiveModelId() {
        try {
            return switch (resolveProvider()) {
                case OPENROUTER -> properties.getOpenrouter().getModelId();
                case BEDROCK -> properties.getModelId();
                case OLLAMA -> resolveOllamaModelName();
            };
        } catch (MindMapGenerationException ex) {
            if (StringUtils.hasText(properties.getOpenrouter().getApiKey())) {
                return properties.getOpenrouter().getModelId();
            }
            if (StringUtils.hasText(properties.getOllama().getModel())) {
                return properties.getOllama().getModel();
            }
            return properties.getModelId();
        }
    }

    /**
     * Returns non-sensitive diagnostic status for OpenRouter, Amazon Bedrock, and local Ollama.
     */
    public Map<String, Object> getDiagnostics() {
        Map<String, Object> status = new LinkedHashMap<>();
        boolean openRouterConfigured = StringUtils.hasText(properties.getOpenrouter().getApiKey());
        boolean bedrockConfigured = hasAwsCredentials();
        List<String> ollamaModels = fetchOllamaModelsSafely();
        boolean ollamaReachable = !ollamaModels.isEmpty();

        status.put("configuredMode", properties.getProvider());
        status.put("openrouterConfigured", openRouterConfigured);
        status.put("bedrockCredentialsConfigured", bedrockConfigured);
        status.put("ollamaUrl", normalizeOllamaUrl(properties.getOllama().getBaseUrl()));
        status.put("ollamaReachable", ollamaReachable);
        status.put("ollamaModels", ollamaModels);

        try {
            Provider active = resolveProvider();
            switch (active) {
                case OPENROUTER -> {
                    status.put("provider", "OpenRouter (Amazon Ergo)");
                    status.put("modelId", properties.getOpenrouter().getModelId());
                    status.put("baseUrl", properties.getOpenrouter().getBaseUrl());
                }
                case BEDROCK -> {
                    status.put("provider", "Amazon Bedrock (Amazon Ergo)");
                    status.put("modelId", properties.getModelId());
                    status.put("region", properties.getRegion());
                }
                case OLLAMA -> {
                    status.put("provider", "Ollama (Local)");
                    status.put("modelId", selectPreferredOllamaModel(ollamaModels));
                }
            }
            status.put("maxTokens", properties.getMaxTokens());
            status.put("credentials", "configured");
        } catch (MindMapGenerationException ex) {
            status.put("provider", "AI Provider (unconfigured)");
            status.put("modelId", properties.getOpenrouter().getModelId() + " / " + properties.getModelId());
            status.put("maxTokens", properties.getMaxTokens());
            status.put("credentials", "missing");
            status.put("credentialsError", ex.getMessage());
        }
        return status;
    }

    Provider resolveProvider() {
        String mode = properties.getProvider() == null
                ? "auto"
                : properties.getProvider().trim().toLowerCase(Locale.ROOT);

        boolean hasOpenRouter = StringUtils.hasText(properties.getOpenrouter().getApiKey());
        boolean hasBedrock = hasAwsCredentials();

        return switch (mode) {
            case "openrouter" -> {
                if (!hasOpenRouter) {
                    throw new MindMapGenerationException(
                            "AMAZON_ERGO_PROVIDER is set to 'openrouter', but OPENROUTER_API_KEY is missing in .env.");
                }
                yield Provider.OPENROUTER;
            }
            case "bedrock" -> {
                if (!hasBedrock) {
                    throw new MindMapGenerationException(
                            "AMAZON_ERGO_PROVIDER is set to 'bedrock', but AWS credentials are missing.");
                }
                yield Provider.BEDROCK;
            }
            case "ollama" -> Provider.OLLAMA;
            case "auto", "" -> {
                if (hasOpenRouter) {
                    yield Provider.OPENROUTER;
                }
                if (hasBedrock) {
                    yield Provider.BEDROCK;
                }
                if (!fetchOllamaModelsSafely().isEmpty() || StringUtils.hasText(properties.getOllama().getModel())) {
                    yield Provider.OLLAMA;
                }
                throw new MindMapGenerationException(
                        "No AI provider configured. Set OPENROUTER_API_KEY in .env, configure AWS Bedrock credentials, "
                                + "or start local Ollama (" + normalizeOllamaUrl(properties.getOllama().getBaseUrl()) + ").");
            }
            default -> throw new MindMapGenerationException(
                    "Unsupported AMAZON_ERGO_PROVIDER '" + properties.getProvider()
                            + "'. Expected 'auto', 'openrouter', 'bedrock', or 'ollama'.");
        };
    }

    private boolean hasAwsCredentials() {
        try {
            credentialsProvider.resolveCredentials();
            return true;
        } catch (Exception ex) {
            return false;
        }
    }

    private String invokeOpenRouter(String topic) {
        ErgoProperties.OpenRouterProperties orProps = properties.getOpenrouter();
        String endpoint = normalizeBaseUrl(orProps.getBaseUrl(), "https://openrouter.ai/api/v1") + "/chat/completions";
        log.info("Generating mind map for topic '{}' using Amazon Ergo via OpenRouter ({})",
                topic, orProps.getModelId());

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", orProps.getModelId());
        body.put("messages", List.of(
                Map.of("role", "system", "content", SYSTEM_PROMPT),
                Map.of("role", "user", "content", buildPrompt(topic))));
        body.put("max_tokens", properties.getMaxTokens());
        body.put("temperature", properties.getTemperature());

        try {
            RestClient.RequestBodySpec request = restClient.post()
                    .uri(endpoint)
                    .contentType(MediaType.APPLICATION_JSON)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + orProps.getApiKey().trim());

            if (StringUtils.hasText(orProps.getSiteUrl())) {
                request.header("HTTP-Referer", orProps.getSiteUrl());
            }
            if (StringUtils.hasText(orProps.getAppName())) {
                request.header("X-Title", orProps.getAppName());
            }

            String rawResponse = request.body(body)
                    .retrieve()
                    .body(String.class);

            if (!StringUtils.hasText(rawResponse)) {
                throw new MindMapGenerationException("Empty response received from OpenRouter.");
            }

            return extractOpenRouterContent(rawResponse);
        } catch (RestClientResponseException ex) {
            String detail = extractOpenRouterErrorMessage(ex.getResponseBodyAsString());
            log.error("OpenRouter API error ({}): {}", ex.getStatusCode().value(), detail);
            throw new MindMapGenerationException(
                    "Amazon Ergo (OpenRouter) request failed (" + ex.getStatusCode().value() + "): " + detail, ex);
        } catch (RestClientException ex) {
            log.error("OpenRouter connection error: {}", ex.getMessage());
            throw new MindMapGenerationException(
                    "Failed to connect to OpenRouter for Amazon Ergo: " + ex.getMessage(), ex);
        }
    }

    private String invokeOllama(String topic) {
        String ollamaUrl = normalizeOllamaUrl(properties.getOllama().getBaseUrl());
        String modelName = resolveOllamaModelName();
        log.info("Generating mind map for topic '{}' using local Ollama model '{}'", topic, modelName);

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", modelName);
        body.put("prompt", SYSTEM_PROMPT + "\n\n" + buildPrompt(topic));
        body.put("stream", false);
        body.put("options", Map.of(
                "temperature", properties.getTemperature(),
                "num_predict", Math.min(properties.getMaxTokens(), 4096)));

        try {
            String rawResponse = restClient.post()
                    .uri(ollamaUrl + "/api/generate")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(String.class);

            if (!StringUtils.hasText(rawResponse)) {
                throw new MindMapGenerationException("Empty response received from Ollama.");
            }

            JsonNode root = objectMapper.readTree(rawResponse);
            if (root.hasNonNull("error")) {
                throw new MindMapGenerationException("Ollama API error: " + root.get("error").asText());
            }
            return root.path("response").asText("");
        } catch (RestClientResponseException ex) {
            log.error("Ollama API error ({}): {}", ex.getStatusCode().value(), ex.getResponseBodyAsString());
            throw new MindMapGenerationException(
                    "Ollama API error (" + ex.getStatusCode().value() + "): " + truncate(ex.getResponseBodyAsString(), 300),
                    ex);
        } catch (RestClientException ex) {
            log.error("Cannot connect to Ollama at {}: {}", ollamaUrl, ex.getMessage());
            throw new MindMapGenerationException(
                    "Cannot connect to Ollama at " + ollamaUrl + ". Make sure 'ollama serve' is running.", ex);
        } catch (JsonProcessingException ex) {
            throw new MindMapGenerationException("Failed to parse Ollama response payload.", ex);
        }
    }

    String resolveOllamaModelName() {
        if (StringUtils.hasText(properties.getOllama().getModel())) {
            return properties.getOllama().getModel().trim();
        }
        List<String> models = fetchOllamaModels();
        return selectPreferredOllamaModel(models);
    }

    private List<String> fetchOllamaModelsSafely() {
        try {
            return fetchOllamaModels();
        } catch (Exception ex) {
            return List.of();
        }
    }

    private List<String> fetchOllamaModels() {
        String ollamaUrl = normalizeOllamaUrl(properties.getOllama().getBaseUrl());
        try {
            String raw = restClient.get()
                    .uri(ollamaUrl + "/api/tags")
                    .retrieve()
                    .body(String.class);
            if (!StringUtils.hasText(raw)) {
                throw new MindMapGenerationException("No models found in Ollama. Run: ollama pull llama3");
            }
            JsonNode modelsNode = objectMapper.readTree(raw).path("models");
            List<String> names = new ArrayList<>();
            if (modelsNode.isArray()) {
                for (JsonNode modelNode : modelsNode) {
                    String name = modelNode.path("name").asText("");
                    if (StringUtils.hasText(name)) {
                        names.add(name);
                    }
                }
            }
            if (names.isEmpty()) {
                throw new MindMapGenerationException("No models found in Ollama. Run: ollama pull llama3");
            }
            return names;
        } catch (MindMapGenerationException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new MindMapGenerationException(
                    "Cannot connect to Ollama at " + ollamaUrl + ". Make sure Ollama is running.", ex);
        }
    }

    private String selectPreferredOllamaModel(List<String> available) {
        if (StringUtils.hasText(properties.getOllama().getModel())) {
            return properties.getOllama().getModel().trim();
        }
        for (String preferred : PREFERRED_OLLAMA_MODELS) {
            if (available.contains(preferred)) {
                return preferred;
            }
        }
        for (String name : available) {
            if (name.toLowerCase(Locale.ROOT).contains("llama")) {
                return name;
            }
        }
        return available.isEmpty() ? "llama3" : available.get(0);
    }

    private String extractOpenRouterContent(String rawResponse) {
        try {
            JsonNode root = objectMapper.readTree(rawResponse);
            JsonNode errorNode = root.path("error");
            if (!errorNode.isMissingNode() && !errorNode.isNull()) {
                String msg = errorNode.path("message").asText(errorNode.toString());
                throw new MindMapGenerationException("Amazon Ergo (OpenRouter) error: " + msg);
            }

            JsonNode contentNode = root.path("choices").path(0).path("message").path("content");
            if (contentNode.isTextual()) {
                return contentNode.asText();
            }
            if (contentNode.isArray()) {
                StringBuilder sb = new StringBuilder();
                for (JsonNode part : contentNode) {
                    if (part.hasNonNull("text")) {
                        sb.append(part.get("text").asText());
                    }
                }
                return sb.toString();
            }
            return "";
        } catch (JsonProcessingException ex) {
            throw new MindMapGenerationException("Failed to parse OpenRouter response payload.", ex);
        }
    }

    private String extractOpenRouterErrorMessage(String responseBody) {
        if (!StringUtils.hasText(responseBody)) {
            return "Unknown OpenRouter error";
        }
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            JsonNode msg = root.path("error").path("message");
            if (msg.isTextual() && StringUtils.hasText(msg.asText())) {
                return msg.asText();
            }
        } catch (JsonProcessingException ignored) {
            // Fall back to raw response body below.
        }
        return truncate(responseBody, 300);
    }

    private String invokeBedrock(String topic) {
        log.info("Generating mind map for topic '{}' using Amazon Ergo via Bedrock ({})",
                topic, properties.getModelId());

        Message userMessage = Message.builder()
                .role(ConversationRole.USER)
                .content(ContentBlock.fromText(buildPrompt(topic)))
                .build();

        InferenceConfiguration inferenceConfig = InferenceConfiguration.builder()
                .maxTokens(properties.getMaxTokens())
                .temperature(properties.getTemperature())
                .build();

        ConverseRequest request = ConverseRequest.builder()
                .modelId(properties.getModelId())
                .system(SystemContentBlock.fromText(SYSTEM_PROMPT))
                .messages(userMessage)
                .inferenceConfig(inferenceConfig)
                .build();

        ConverseResponse response;
        try {
            response = bedrockRuntimeClient.converse(request);
        } catch (BedrockRuntimeException ex) {
            String awsMsg = ex.awsErrorDetails() != null
                    ? ex.awsErrorDetails().errorMessage()
                    : ex.getMessage();
            log.error("Amazon Bedrock Converse API error ({}): {}", ex.statusCode(), awsMsg);
            throw new MindMapGenerationException(
                    "Amazon Ergo (Bedrock) request failed: " + awsMsg, ex);
        } catch (SdkClientException ex) {
            log.error("AWS SDK client error invoking Amazon Ergo: {}", ex.getMessage());
            throw new MindMapGenerationException(
                    "Failed to connect to Amazon Bedrock for Amazon Ergo. Check AWS credentials and region ("
                            + properties.getRegion() + "): " + ex.getMessage(),
                    ex);
        }

        return extractBedrockTextContent(response);
    }

    private String extractBedrockTextContent(ConverseResponse response) {
        if (response == null || response.output() == null || response.output().message() == null) {
            return "";
        }
        List<ContentBlock> blocks = response.output().message().content();
        if (blocks == null || blocks.isEmpty()) {
            return "";
        }
        // Reasoning models like Amazon Ergo may emit reasoningContent blocks alongside text blocks.
        return blocks.stream()
                .map(ContentBlock::text)
                .filter(StringUtils::hasText)
                .collect(Collectors.joining("\n"));
    }

    GeneratedMindMapPayload parseMindMapJson(String rawText, String requestedTopic) {
        String cleaned = stripCodeFences(rawText);
        String jsonObject = extractBalancedJsonObject(cleaned);
        if (!StringUtils.hasText(jsonObject)) {
            log.error("Could not locate JSON object in AI output: {}", truncate(rawText, 400));
            throw new MindMapGenerationException("Could not extract JSON from AI response. Please try again.");
        }

        try {
            GeneratedMindMapPayload payload = objectMapper.readValue(jsonObject, GeneratedMindMapPayload.class);
            if (payload.tree() == null) {
                throw new MindMapGenerationException("AI response did not include a mind map tree.");
            }
            String resolvedTopic = StringUtils.hasText(payload.topic()) ? payload.topic() : requestedTopic;
            return new GeneratedMindMapPayload(resolvedTopic, payload.summary(), payload.tree());
        } catch (JsonProcessingException ex) {
            log.error("Malformed JSON from AI provider: {}", ex.getMessage());
            throw new MindMapGenerationException("AI provider returned malformed JSON. Please try again.", ex);
        }
    }

    private String normalizeOllamaUrl(String baseUrl) {
        return normalizeBaseUrl(baseUrl, "http://localhost:11434");
    }

    private String normalizeBaseUrl(String baseUrl, String defaultUrl) {
        if (!StringUtils.hasText(baseUrl)) {
            return defaultUrl;
        }
        return baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
    }

    private String stripCodeFences(String text) {
        return text.replaceAll("(?i)```json\\s*", "")
                .replaceAll("```\\s*", "")
                .trim();
    }

    private String extractBalancedJsonObject(String text) {
        int start = text.indexOf('{');
        if (start < 0) {
            return null;
        }
        int depth = 0;
        boolean inString = false;
        boolean escaped = false;

        for (int i = start; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (inString) {
                if (escaped) {
                    escaped = false;
                } else if (ch == '\\') {
                    escaped = true;
                } else if (ch == '"') {
                    inString = false;
                }
                continue;
            }
            if (ch == '"') {
                inString = true;
            } else if (ch == '{') {
                depth++;
            } else if (ch == '}') {
                depth--;
                if (depth == 0) {
                    return text.substring(start, i + 1);
                }
            }
        }
        return null;
    }

    private String buildPrompt(String topic) {
        return """
                Generate a comprehensive, structured educational mind map for the topic: "%s".

                Return ONLY valid JSON (no markdown, no explanation, no code blocks) in this exact format:
                {
                  "topic": "%s",
                  "summary": "2-3 sentence overview of the topic",
                  "tree": {
                    "id": "root",
                    "label": "%s",
                    "type": "root",
                    "description": "Core concept description",
                    "icon": "🧠",
                    "color": "#6366f1",
                    "points": ["key point 1", "key point 2", "key point 3"],
                    "children": [
                      {
                        "id": "branch1",
                        "label": "Main Branch Name",
                        "type": "branch",
                        "description": "Branch description for revision",
                        "icon": "📌",
                        "color": "#f59e0b",
                        "points": [
                          "Important point 1 with detail",
                          "Important point 2 with detail",
                          "Important point 3 with detail"
                        ],
                        "children": [
                          {
                            "id": "leaf1_1",
                            "label": "Sub-topic",
                            "type": "leaf",
                            "description": "Detailed explanation for revision",
                            "icon": "💡",
                            "color": "#10b981",
                            "points": ["Detail 1", "Detail 2", "Detail 3"],
                            "children": []
                          }
                        ]
                      }
                    ]
                  }
                }

                Requirements:
                - Create 5-7 main branches covering all key aspects
                - Each branch should have 2-4 leaf nodes
                - Use relevant emojis for icons
                - Use distinct hex color codes for each branch
                - Points should be educational and useful for revision
                - IMPORTANT: Return ONLY the JSON object, nothing else
                """.formatted(topic, topic, topic);
    }

    private String truncate(String s, int maxLen) {
        return s.length() <= maxLen ? s : s.substring(0, maxLen) + "...";
    }
}
