package com.happykanbangroup.happykanban;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;

@SpringBootApplication
@EnableWebSecurity
public class HappykanbanApplication {

	public static void main(String[] args) {
		SpringApplication.run(HappykanbanApplication.class, args);
	}
}
