package com.example.SabkiCar;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class IndianCarApplication {

	public static void main(String[] args) {
		SpringApplication.run(IndianCarApplication.class, args);
	}

}
