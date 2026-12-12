package com.mindmapai;

import com.mindmapai.config.ErgoProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(ErgoProperties.class)
public class MindMapAiApplication {

    public static void main(String[] args) {
        SpringApplication.run(MindMapAiApplication.class, args);
    }
}
