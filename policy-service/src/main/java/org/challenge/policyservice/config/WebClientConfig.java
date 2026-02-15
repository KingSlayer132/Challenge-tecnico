package org.challenge.policyservice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.beans.factory.annotation.Value;

@Configuration
public class WebClientConfig {

    @Bean
    WebClient userWebClient(
            @Value("${services.user.base-url}") String baseUrl,
            WebClient.Builder builder
    ) {
        return builder.baseUrl(baseUrl).build();
    }
}
