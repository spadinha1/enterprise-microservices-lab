package com.enterprise.lab.identity.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.enterprise.lab.identity.config.JwtService;
import com.enterprise.lab.identity.domain.User;
import com.enterprise.lab.identity.dto.LoginRequest;
import com.enterprise.lab.identity.dto.LoginResponse;
import com.enterprise.lab.identity.dto.UserRegistrationRequest;
import com.enterprise.lab.identity.dto.UserResponse;
import com.enterprise.lab.identity.exception.DuplicateUserException;
import com.enterprise.lab.identity.repository.UserRepository;

@Service
public class UserService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;

	private final AuthenticationManager authenticationManager;
	private final JwtService jwtService;

	@Value("${app.security.jwt.expiration}")
	private long expiration;

	UserService(UserRepository userRepository, PasswordEncoder passwordEncoder,
			AuthenticationManager authenticationManager, JwtService jwtService) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.authenticationManager = authenticationManager;
		this.jwtService = jwtService;
	}

	@Transactional
	public void register(String username, String rawPassword) {

		if (userRepository.existsByUsername(username)) {
			throw new DuplicateUserException(username);
		}

		User user = new User(username, passwordEncoder.encode(rawPassword), "ROLE_USER");

		userRepository.save(user);
	}

	@Transactional
	public UserResponse register(UserRegistrationRequest request) {

		if (userRepository.existsByUsername(request.username())) {
			throw new DuplicateUserException(request.username());
		}

		User user = new User(request.username(), passwordEncoder.encode(request.password()), "ROLE_USER");

		User saved = userRepository.save(user);

		return new UserResponse(saved.getId(), saved.getUsername(), saved.getRole());
	}

	public LoginResponse authenticate(LoginRequest request) {

		Authentication authentication = authenticationManager
				.authenticate(new UsernamePasswordAuthenticationToken(request.username(), request.password()));

		User user = userRepository.findByUsername(authentication.getName())
				.orElseThrow(() -> new UsernameNotFoundException("User not found"));

		String token = jwtService.generateToken(user);

		return new LoginResponse(token, "Bearer",user.getUsername(), user.getRole(), expiration);
	}

}