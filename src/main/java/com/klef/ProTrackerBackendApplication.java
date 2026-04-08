package com.klef;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import com.klef.model.User;
import com.klef.repository.UserRepository;

@SpringBootApplication
public class ProTrackerBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(ProTrackerBackendApplication.class, args);
	}

	@Bean
	CommandLineRunner initDatabase(UserRepository userRepository) {
		return args -> {
			if (!userRepository.existsByEmail("rahul@example.com")) {
				User student = new User("Rahul", "rahul@example.com", "Password123", "student");
				student.setDepartment("Computer Science and Engineering (CSE)");
				student.setYear("3rd Year");
				userRepository.save(student);
			}
			if (!userRepository.existsByEmail("praveen@example.edu")) {
				User faculty = new User("Praveen", "praveen@example.edu", "Password123", "faculty");
				faculty.setDepartment("Computer Science and Engineering (CSE)");
				userRepository.save(faculty);
			}
			if (!userRepository.existsByEmail("hari@example.edu")) {
				User admin = new User("Hari", "hari@example.edu", "Password123", "admin");
				admin.setDepartment("Computer Science and Engineering (CSE)");
				userRepository.save(admin);
			}
		};
	}

}
