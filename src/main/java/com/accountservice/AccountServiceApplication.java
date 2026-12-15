
package com.accountservice;

import java.util.Collections;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class AccountServiceApplication {

	public static void main(String[] args) {
		SpringApplication application = new SpringApplication(AccountServiceApplication.class);

		application.setDefaultProperties(Collections.singletonMap("spring.config.additional-location",
				"file:./resources/config/config.properties"));

		application.run(args);
	}
}
