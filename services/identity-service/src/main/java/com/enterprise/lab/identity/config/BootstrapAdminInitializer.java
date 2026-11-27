package com.enterprise.lab.identity.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.enterprise.lab.identity.domain.User;
import com.enterprise.lab.identity.repository.UserRepository;

@Component
public class BootstrapAdminInitializer {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;

	@Value("${app.security.bootstrap-admin.username}")
	private String username;

	@Value("${app.security.bootstrap-admin.password}")
	private String password;

	BootstrapAdminInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@Bean
	ApplicationRunner initializeAdmin() {
		return _ -> {

			if (userRepository.existsByUsername(username)) {
				System.out.println("Bootstrap admin already exists.");
				return;
			}

			User admin = new User(username, passwordEncoder.encode(password), "ROLE_ADMIN");

			userRepository.save(admin);

			System.out.println("Bootstrap admin created successfully.");
		};
	}
}