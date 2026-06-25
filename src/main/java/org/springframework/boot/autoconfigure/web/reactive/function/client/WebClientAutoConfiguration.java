package org.springframework.boot.autoconfigure.web.reactive.function.client;

import org.springframework.context.annotation.Configuration;

/**
 * Dummy class to satisfy Spring AI 1.0.x compatibility with Spring Boot 4.0.x.
 * Spring AI references this class in @AutoConfigureAfter, but it has been moved/removed in Spring Boot 4.0.
 */
@Configuration
public class WebClientAutoConfiguration {
}
