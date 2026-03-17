package com.example.FinanceTrackerBotV2;

import jakarta.persistence.Entity;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = {"com.example.FinanceTrackerBotV2", "func"})
@EntityScan(basePackages = "db")
public class FinanceTrackerBotV2Application {

	public static void main(String[] args) {
		SpringApplication.run(FinanceTrackerBotV2Application.class, args);
	}

}