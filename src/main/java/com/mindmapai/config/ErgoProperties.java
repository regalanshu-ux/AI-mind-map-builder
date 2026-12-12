package com.mindmapai.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuration properties for Amazon Ergo (via OpenRouter or Amazon Bedrock) and local Ollama fallback.
 */
@ConfigurationProperties(prefix = "amazon.ergo")
public class ErgoProperties {

    private String provider = "auto";
    private String region = "us-east-1";
    private String modelId = "global.amazon.ergo-1.0";
    private int maxTokens = 8192;
    private float temperature = 0.7f;
    private int timeoutSeconds = 120;
    private String accessKeyId = "";
    private String secretAccessKey = "";
    private String sessionToken = "";
    private OpenRouterProperties openrouter = new OpenRouterProperties();
    private OllamaProperties ollama = new OllamaProperties();

    public static class OpenRouterProperties {
        private String apiKey = "";
        private String baseUrl = "https://openrouter.ai/api/v1";
        private String modelId = "amazon/ergo-1.0";
        private String siteUrl = "http://localhost:5000";
        private String appName = "MindMap AI";

        public String getApiKey() {
            return apiKey;
        }

        public void setApiKey(String apiKey) {
            this.apiKey = apiKey;
        }

        public String getBaseUrl() {
            return baseUrl;
        }

        public void setBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
        }

        public String getModelId() {
            return modelId;
        }

        public void setModelId(String modelId) {
            this.modelId = modelId;
        }

        public String getSiteUrl() {
            return siteUrl;
        }

        public void setSiteUrl(String siteUrl) {
            this.siteUrl = siteUrl;
        }

        public String getAppName() {
            return appName;
        }

        public void setAppName(String appName) {
            this.appName = appName;
        }
    }

    public static class OllamaProperties {
        private String baseUrl = "http://localhost:11434";
        private String model = "";

        public String getBaseUrl() {
            return baseUrl;
        }

        public void setBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
        }

        public String getModel() {
            return model;
        }

        public void setModel(String model) {
            this.model = model;
        }
    }

    public String getProvider() {
        return provider;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public String getModelId() {
        return modelId;
    }

    public void setModelId(String modelId) {
        this.modelId = modelId;
    }

    public int getMaxTokens() {
        return maxTokens;
    }

    public void setMaxTokens(int maxTokens) {
        this.maxTokens = maxTokens;
    }

    public float getTemperature() {
        return temperature;
    }

    public void setTemperature(float temperature) {
        this.temperature = temperature;
    }

    public int getTimeoutSeconds() {
        return timeoutSeconds;
    }

    public void setTimeoutSeconds(int timeoutSeconds) {
        this.timeoutSeconds = timeoutSeconds;
    }

    public String getAccessKeyId() {
        return accessKeyId;
    }

    public void setAccessKeyId(String accessKeyId) {
        this.accessKeyId = accessKeyId;
    }

    public String getSecretAccessKey() {
        return secretAccessKey;
    }

    public void setSecretAccessKey(String secretAccessKey) {
        this.secretAccessKey = secretAccessKey;
    }

    public String getSessionToken() {
        return sessionToken;
    }

    public void setSessionToken(String sessionToken) {
        this.sessionToken = sessionToken;
    }

    public OpenRouterProperties getOpenrouter() {
        return openrouter;
    }

    public void setOpenrouter(OpenRouterProperties openrouter) {
        this.openrouter = openrouter != null ? openrouter : new OpenRouterProperties();
    }

    public OllamaProperties getOllama() {
        return ollama;
    }

    public void setOllama(OllamaProperties ollama) {
        this.ollama = ollama != null ? ollama : new OllamaProperties();
    }
}
