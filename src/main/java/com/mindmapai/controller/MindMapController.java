package com.mindmapai.controller;

import com.mindmapai.dto.GenerateMindMapRequest;
import com.mindmapai.dto.GenerateMindMapResponse;
import com.mindmapai.model.MindMap;
import com.mindmapai.service.MindMapService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST endpoints for generating, retrieving, and deleting mind maps.
 */
@RestController
@RequestMapping("/api/mindmap")
public class MindMapController {

    private final MindMapService mindMapService;

    public MindMapController(MindMapService mindMapService) {
        this.mindMapService = mindMapService;
    }

    @PostMapping("/generate")
    public GenerateMindMapResponse generate(@Valid @RequestBody GenerateMindMapRequest request) {
        MindMap created = mindMapService.generateAndSave(request.topic());
        return new GenerateMindMapResponse(true, created);
    }

    @GetMapping
    public List<MindMap> listRecent() {
        return mindMapService.getRecentMindMaps();
    }

    @GetMapping("/{id}")
    public MindMap getById(@PathVariable String id) {
        return mindMapService.getMindMapById(id);
    }

    @DeleteMapping("/{id}")
    public Map<String, Boolean> delete(@PathVariable String id) {
        mindMapService.deleteMindMap(id);
        return Map.of("success", true);
    }
}
