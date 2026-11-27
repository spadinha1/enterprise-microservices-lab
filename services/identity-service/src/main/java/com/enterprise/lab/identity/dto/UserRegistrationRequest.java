package com.enterprise.lab.identity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserRegistrationRequest(

		@NotBlank @Size(min = 3, max = 150) String username,

		@NotBlank @Size(min = 8, max = 100) String password

) {
}