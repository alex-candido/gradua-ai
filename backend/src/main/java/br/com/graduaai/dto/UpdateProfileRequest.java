package br.com.graduaai.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
public record UpdateProfileRequest(
		@Size(max = 150) @Pattern(regexp = ".*\\S.*", message = "{validation.name.not-blank}") String name) {
}
