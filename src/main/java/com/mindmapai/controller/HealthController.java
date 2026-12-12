package com.mindmapai.controller;

import com.mindmapai.service.AmazonErgoService;
import java.util.LinkedHashMap;
import java.util.Map;
import org.bson.Document;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Health check and diagnostic endpoints for Amazon Ergo and MongoDB connectivity.
 */
@RestController
public class HealthController {

    private final AmazonErgoService amazonErgoService;
    private final MongoTemplate mongoTemplate;

    public HealthController(AmazonErgoService amazonErgoService, MongoTemplate mongoTemplate) {
        this.amazonErgoService = amazonErgoService;
        this.mongoTemplate = mongoTemplate;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "ok");
    }

    @GetMapping("/api/debug")
    public ResponseEntity<Map<String, Object>> debug() {
        Map<String, Object> response = new LinkedHashMap<>(amazonErgoService.getDiagnostics());

        boolean mongoConnected = false;
        try {
            mongoTemplate.executeCommand(new Document("ping", 1));
            mongoConnected = true;
            response.put("mongodb", "connected");
        } catch (Exception ex) {
            response.put("mongodb", "FAILED");
            response.put("mongodbError", ex.getMessage());
        }

        boolean credentialsConfigured = "configured".equals(response.get("credentials"));
        HttpStatus status = (credentialsConfigured && mongoConnected)
                ? HttpStatus.OK
                : HttpStatus.SERVICE_UNAVAILABLE;

        return ResponseEntity.status(status).body(response);
    }
}
