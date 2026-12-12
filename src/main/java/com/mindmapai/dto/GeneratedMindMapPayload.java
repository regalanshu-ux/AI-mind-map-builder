package com.mindmapai.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.mindmapai.model.MindMapNode;

/**
 * Structured JSON payload produced by Amazon Ergo for a mind map.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record GeneratedMindMapPayload(
        String topic,
        String summary,
        MindMapNode tree) {
}
