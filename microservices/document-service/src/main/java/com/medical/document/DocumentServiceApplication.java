package com.medical.document;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import com.medical.document.config.QdrantProperties;
import com.medical.document.config.VectorStoreProperties;

@SpringBootApplication
@EnableDiscoveryClient
@EnableConfigurationProperties({QdrantProperties.class, VectorStoreProperties.class})
@MapperScan("com.medical.document.mapper")
public class DocumentServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(DocumentServiceApplication.class, args);
    }
}
