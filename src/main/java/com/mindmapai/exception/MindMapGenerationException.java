package com.mindmapai.exception;

/**
 * Thrown when mind map generation via Amazon Ergo fails or returns invalid output.
 */
public class MindMapGenerationException extends RuntimeException {

    public MindMapGenerationException(String message) {
        super(message);
    }

    public MindMapGenerationException(String message, Throwable cause) {
        super(message, cause);
    }
}
