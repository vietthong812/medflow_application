package com.medflow.medflow_backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class MedflowBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(MedflowBackendApplication.class, args);
	}

}
