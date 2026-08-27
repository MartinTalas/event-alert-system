package com.martintalas.eventalertsystem;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class EventalertsystemApplication {

	public static void main(String[] args) {
		SpringApplication.run(EventalertsystemApplication.class, args);
	}

}
