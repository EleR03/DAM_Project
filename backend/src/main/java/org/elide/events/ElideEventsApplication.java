package org.elide.events;

import org.elide.events.spring.AppScanConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;

/** Spring Boot entry point. Sprint 4: REST services (org.elide.events.application.rest); persistence through Spring Data JPA (application.properties). */
@SpringBootApplication
@Import(AppScanConfig.class)
public class ElideEventsApplication {
	public static void main(String[] args) {
		SpringApplication.run(ElideEventsApplication.class, args);
	}
}
