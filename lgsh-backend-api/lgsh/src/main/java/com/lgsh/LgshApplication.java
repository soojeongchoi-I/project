package com.lgsh;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@EnableAsync
@SpringBootApplication
public class LgshApplication {

	public static void main(String[] args) {
		SpringApplication.run(LgshApplication.class, args);
	}

}
