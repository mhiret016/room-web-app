package com.linkedin.roomwebapp;

import com.linkedin.roomwebapp.repository.RoomRepository;
import com.linkedin.roomwebapp.repository.StaffRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class RoomWebAppApplication {

	public static void main(String[] args) {
		SpringApplication.run(RoomWebAppApplication.class, args);
	}

	@Bean
	public CommandLineRunner run(RoomRepository roomRepository, StaffRepository staffRepository){
		return args -> {
			System.out.println("**** ROOMS ****");
			roomRepository.findAll().forEach(System.out::println);
			System.out.println("\n\n**** STAFF ****");
			staffRepository.findAll().forEach(System.out::println);
		};
	} //this helps us to see the data in the database when the application starts without
	// needing to create separate endpoints or UI components.
}
