package com.mindmapai.repository;

import com.mindmapai.model.MindMap;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

/**
 * Spring Data MongoDB repository for mind map documents.
 */
public interface MindMapRepository extends MongoRepository<MindMap, String> {

    List<MindMap> findTop20ByOrderByCreatedAtDesc();
}
