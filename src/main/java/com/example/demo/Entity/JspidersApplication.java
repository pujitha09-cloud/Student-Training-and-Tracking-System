package com.example.demo.Entity;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "com.example.demo")
@EnableJpaRepositories(basePackages = "com.example.demo.repo")
public class JspidersApplication {

	public static void main(String[] args) {
		SpringApplication.run(JspidersApplication.class, args);
	}

}
