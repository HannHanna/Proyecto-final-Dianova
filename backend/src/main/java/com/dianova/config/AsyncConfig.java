package com.dianova.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

/** @Async: los avisos (correo y SMS) salen en otro hilo. */
@Configuration
@EnableAsync
public class AsyncConfig {
}
