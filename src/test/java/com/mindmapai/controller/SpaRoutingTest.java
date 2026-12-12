package com.mindmapai.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.mindmapai.service.MindMapService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(MindMapController.class)
class SpaRoutingTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MindMapService mindMapService;

    @Test
    void rootServesBundledReactIndex() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(forwardedUrl("index.html"));
    }

    @Test
    void clientRoutesFallbackToReactIndexWhileUnknownApiReturns404() throws Exception {
        mockMvc.perform(get("/history"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/map/sample-id"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/nonexistent"))
                .andExpect(status().isNotFound());
    }
}
