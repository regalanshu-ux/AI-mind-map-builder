package com.mindmapai.controller;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.mindmapai.exception.MindMapNotFoundException;
import com.mindmapai.model.MindMap;
import com.mindmapai.model.MindMapNode;
import com.mindmapai.service.MindMapService;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(MindMapController.class)
class MindMapControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MindMapService mindMapService;

    @Test
    void generateReturnsMindMapWithMongoIdField() throws Exception {
        MindMapNode tree = new MindMapNode();
        tree.setId("root");
        tree.setLabel("Photosynthesis");
        tree.setType("root");

        MindMap mindMap = new MindMap(
                "Photosynthesis",
                "Plants convert light into chemical energy.",
                tree,
                "global.amazon.ergo-1.0",
                Instant.parse("2026-01-01T00:00:00Z"));
        mindMap.setId("abc123");

        when(mindMapService.generateAndSave("Photosynthesis")).thenReturn(mindMap);

        mockMvc.perform(post("/api/mindmap/generate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"topic": "Photosynthesis"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.mindMap._id").value("abc123"))
                .andExpect(jsonPath("$.mindMap.topic").value("Photosynthesis"));
    }

    @Test
    void generateRejectsBlankTopic() throws Exception {
        mockMvc.perform(post("/api/mindmap/generate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"topic": "   "}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Topic is required"));
    }

    @Test
    void listAndGetAndDeleteMindMaps() throws Exception {
        MindMap mindMap = new MindMap("AI", "Summary", new MindMapNode(), "global.amazon.ergo-1.0", Instant.now());
        mindMap.setId("id-1");

        when(mindMapService.getRecentMindMaps()).thenReturn(List.of(mindMap));
        when(mindMapService.getMindMapById("id-1")).thenReturn(mindMap);
        when(mindMapService.getMindMapById("missing")).thenThrow(new MindMapNotFoundException("missing"));
        doNothing().when(mindMapService).deleteMindMap("id-1");

        mockMvc.perform(get("/api/mindmap"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]._id").value("id-1"));

        mockMvc.perform(get("/api/mindmap/id-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._id").value("id-1"));

        mockMvc.perform(get("/api/mindmap/missing"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Not found"));

        mockMvc.perform(delete("/api/mindmap/id-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }
}
