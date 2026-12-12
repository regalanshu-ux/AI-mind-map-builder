package com.mindmapai.dto;

import com.mindmapai.model.MindMap;

/**
 * API response returned after generating and persisting a mind map.
 */
public record GenerateMindMapResponse(boolean success, MindMap mindMap) {
}
