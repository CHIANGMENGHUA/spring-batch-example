package com.javatechie.spring.batch;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class BatchProcessingDemoApplication {

	private static final Logger LOGGER = LogManager.getLogger(BatchProcessingDemoApplication.class);

	public static void main(String[] args) {
		LOGGER.info("Starting Spring Batch Processing Demo Application");
		SpringApplication.run(BatchProcessingDemoApplication.class, args);
		LOGGER.info("Spring Batch Processing Demo Application started successfully");
	}

}
