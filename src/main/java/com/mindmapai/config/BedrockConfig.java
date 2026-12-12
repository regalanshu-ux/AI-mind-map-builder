package com.mindmapai.config;

import java.time.Duration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider;
import software.amazon.awssdk.auth.credentials.AwsSessionCredentials;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.client.config.ClientOverrideConfiguration;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.bedrockruntime.BedrockRuntimeClient;

/**
 * Configures the AWS SDK v2 BedrockRuntimeClient for invoking Amazon Ergo.
 */
@Configuration
public class BedrockConfig {

    @Bean
    public AwsCredentialsProvider awsCredentialsProvider(ErgoProperties properties) {
        if (StringUtils.hasText(properties.getAccessKeyId())
                && StringUtils.hasText(properties.getSecretAccessKey())) {
            if (StringUtils.hasText(properties.getSessionToken())) {
                return StaticCredentialsProvider.create(AwsSessionCredentials.create(
                        properties.getAccessKeyId(),
                        properties.getSecretAccessKey(),
                        properties.getSessionToken()));
            }
            return StaticCredentialsProvider.create(AwsBasicCredentials.create(
                    properties.getAccessKeyId(),
                    properties.getSecretAccessKey()));
        }
        return DefaultCredentialsProvider.builder().build();
    }

    @Bean(destroyMethod = "close")
    public BedrockRuntimeClient bedrockRuntimeClient(
            ErgoProperties properties,
            AwsCredentialsProvider credentialsProvider) {
        ClientOverrideConfiguration overrideConfig = ClientOverrideConfiguration.builder()
                .apiCallTimeout(Duration.ofSeconds(properties.getTimeoutSeconds()))
                .build();

        return BedrockRuntimeClient.builder()
                .region(Region.of(properties.getRegion()))
                .credentialsProvider(credentialsProvider)
                .overrideConfiguration(overrideConfig)
                .build();
    }
}
