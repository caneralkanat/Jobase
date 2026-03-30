package com.jobase.jobase;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@ComponentScan(basePackages = {"com.jobase.jobase", "com.jobase.controller", "com.jobase.service"})
@EnableJpaRepositories(basePackages = "com.jobase.repository")
@EntityScan(basePackages = "com.jobase.model")
public class JobaseApplication {

	public static void main(String[] args) {
		SpringApplication.run(JobaseApplication.class, args);
	}

}
