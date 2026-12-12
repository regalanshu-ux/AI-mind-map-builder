package com.mindmapai.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.ArrayList;
import java.util.List;

/**
 * Recursive tree node representing a root topic, main branch, or leaf sub-topic.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class MindMapNode {

    private String id;
    private String label;
    private String type;
    private String description;
    private String icon;
    private String color;
    private List<String> points = new ArrayList<>();
    private List<MindMapNode> children = new ArrayList<>();

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public List<String> getPoints() {
        return points;
    }

    public void setPoints(List<String> points) {
        this.points = points != null ? points : new ArrayList<>();
    }

    public List<MindMapNode> getChildren() {
        return children;
    }

    public void setChildren(List<MindMapNode> children) {
        this.children = children != null ? children : new ArrayList<>();
    }
}
