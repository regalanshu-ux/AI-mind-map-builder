package com.mindmapai.service;

import com.mindmapai.dto.GeneratedMindMapPayload;
import com.mindmapai.exception.MindMapNotFoundException;
import com.mindmapai.model.MindMap;
import com.mindmapai.repository.MindMapRepository;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Coordinates mind map generation with Amazon Ergo and persistence in MongoDB.
 */
@Service
public class MindMapService {

    private final AmazonErgoService amazonErgoService;
    private final MindMapRepository mindMapRepository;

    public MindMapService(
            AmazonErgoService amazonErgoService,
            MindMapRepository mindMapRepository) {
        this.amazonErgoService = amazonErgoService;
        this.mindMapRepository = mindMapRepository;
    }

    public MindMap generateAndSave(String rawTopic) {
        String topic = rawTopic.trim();
        GeneratedMindMapPayload generated = amazonErgoService.generateMindMap(topic);

        MindMap mindMap = new MindMap(
                generated.topic(),
                generated.summary(),
                generated.tree(),
                amazonErgoService.getActiveModelId(),
                Instant.now());

        return mindMapRepository.save(mindMap);
    }

    public List<MindMap> getRecentMindMaps() {
        return mindMapRepository.findTop20ByOrderByCreatedAtDesc();
    }

    public MindMap getMindMapById(String id) {
        return mindMapRepository.findById(id)
                .orElseThrow(() -> new MindMapNotFoundException(id));
    }

    public void deleteMindMap(String id) {
        mindMapRepository.deleteById(id);
    }
}
