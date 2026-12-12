package com.mindmapai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request body for generating a new mind map.
 */
public record GenerateMindMapRequest(
        @NotBlank(message = "Topic is required")
        @Size(max = 200, message = "Topic must be at most 200 characters")
        String topic) {
}
