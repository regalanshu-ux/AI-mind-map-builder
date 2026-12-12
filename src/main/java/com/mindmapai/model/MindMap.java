package com.mindmapai.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * MongoDB document representing a generated mind map.
 */
@Document(collection = "mindmaps")
public class MindMap {

    @Id
    @JsonProperty("_id")
    private String id;

    private String topic;
    private String summary;
    private MindMapNode tree;
    private String modelId;

    @Indexed
    private Instant createdAt;

    public MindMap() {
    }

    public MindMap(String topic, String summary, MindMapNode tree, String modelId, Instant createdAt) {
        this.topic = topic;
        this.summary = summary;
        this.tree = tree;
        this.modelId = modelId;
        this.createdAt = createdAt;
    }

    @JsonProperty("_id")
    public String getId() {
        return id;
    }

    @JsonProperty("_id")
    public void setId(String id) {
        this.id = id;
    }

    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public MindMapNode getTree() {
        return tree;
    }

    public void setTree(MindMapNode tree) {
        this.tree = tree;
    }

    public String getModelId() {
        return modelId;
    }

    public void setModelId(String modelId) {
        this.modelId = modelId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
