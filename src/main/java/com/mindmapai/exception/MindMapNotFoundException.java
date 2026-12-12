package com.mindmapai.exception;

/**
 * Thrown when a requested mind map ID does not exist in MongoDB.
 */
public class MindMapNotFoundException extends RuntimeException {

    public MindMapNotFoundException(String id) {
        super("Not found");
    }
}
