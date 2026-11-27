package com.enterprise.lab.identity.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.enterprise.lab.identity.dto.LoginRequest;
import com.enterprise.lab.identity.dto.LoginResponse;
import com.enterprise.lab.identity.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

	private final UserService userService;

	AuthController(UserService userService) {
		this.userService = userService;
	}

	@PostMapping("/login")
	ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {

		LoginResponse response = userService.authenticate(request);

		return ResponseEntity.ok(response);
	}
}