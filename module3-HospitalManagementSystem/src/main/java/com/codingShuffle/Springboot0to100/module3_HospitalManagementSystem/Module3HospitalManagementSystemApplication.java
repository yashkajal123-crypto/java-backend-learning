package com.codingShuffle.Springboot0to100.module3_HospitalManagementSystem;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Entry point. @SpringBootApplication = @Configuration + @EnableAutoConfiguration + @ComponentScan.
// Auto-configuration sees spring-boot-starter-data-jpa + the postgres driver and sets up the DataSource,
// Hibernate (EntityManagerFactory), transactions and the Spring Data repositories for us.
@SpringBootApplication
public class Module3HospitalManagementSystemApplication {

	public static void main(String[] args) {
		SpringApplication.run(Module3HospitalManagementSystemApplication.class, args);
	}

}
