package com.br.intellecti;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class IntellectiApplication {

	public static void main(String[] args) {
		SpringApplication.run(IntellectiApplication.class, args);
	}

}
