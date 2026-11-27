package com.dianova.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * @Async: los avisos (correo, SMS, WhatsApp) salen en otro hilo.
 * @Scheduled: recordatorio diario de entregas.
 */
@Configuration
@EnableAsync
@EnableScheduling
public class AsyncConfig {
}
