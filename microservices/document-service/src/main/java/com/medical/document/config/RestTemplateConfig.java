package com.medical.document.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.context.annotation.Primary;
import org.springframework.web.client.RestTemplate;

@Configuration
public class RestTemplateConfig {

    @Value("${ai.embedding.timeout.connect:5000}")
    private int connectTimeout;

    @Value("${ai.embedding.timeout.read:30000}")
    private int readTimeout;

    @Value("${rag.qdrant.timeout-ms:5000}")
    private int qdrantTimeout;

    @Bean
    @Primary
    public RestTemplate restTemplate() {
        return createRestTemplate(connectTimeout, readTimeout);
    }

    @Bean
    @Qualifier("qdrantRestTemplate")
    public RestTemplate qdrantRestTemplate() {
        return createRestTemplate(qdrantTimeout, qdrantTimeout);
    }

    private RestTemplate createRestTemplate(int connectTimeoutMs, int readTimeoutMs) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(connectTimeoutMs);
        factory.setReadTimeout(readTimeoutMs);
        return new RestTemplate(factory);
    }
}
