package com.cjk.config;

import com.cjk.config.properties.MinioProterties;
import io.minio.MinioClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MinioConfiguration {

    @Autowired
    private MinioProterties minioProterties;

    @Bean
    public MinioClient minioClient() {
        return MinioClient.builder()
                .endpoint(minioProterties.getEndPoint())
                .credentials(minioProterties.getAccessKey(), minioProterties.getSecretKey())
                .build();
    }
}
