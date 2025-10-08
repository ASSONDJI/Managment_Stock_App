package com.example.Manager_Stock_Api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ManagerStockApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(ManagerStockApiApplication.class, args);
	}

}
