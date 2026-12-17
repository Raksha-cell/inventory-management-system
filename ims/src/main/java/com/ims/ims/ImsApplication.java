package com.ims.ims;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ImsApplication {

	public static void main(String[] args) {

		SpringApplication.run(ImsApplication.class, args);
		System.out.println("🎉 Inventory management system started successfully!");
		System.out.println("📋 Open your browser at: http://localhost:8080/");
	}

}
