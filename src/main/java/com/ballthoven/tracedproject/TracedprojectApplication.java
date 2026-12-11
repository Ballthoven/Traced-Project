package com.ballthoven.tracedproject;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class TracedprojectApplication {

	public static void main(String[] args) {
		SpringApplication.run(TracedprojectApplication.class, args);
	}

}
