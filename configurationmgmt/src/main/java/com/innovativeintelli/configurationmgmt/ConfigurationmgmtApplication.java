package com.innovativeintelli.configurationmgmt;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class ConfigurationmgmtApplication {

	public static void main(String[] args) {
		SpringApplication.run(ConfigurationmgmtApplication.class, args);
	}
}
