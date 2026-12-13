package com.queue.queuesystem;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
@EnableScheduling
@SpringBootApplication
public class QueuesystemApplication {

	public static void main(String[] args) {
		SpringApplication.run(QueuesystemApplication.class, args);
	}

}
