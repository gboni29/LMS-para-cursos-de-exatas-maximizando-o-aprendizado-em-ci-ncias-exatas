package com.lms.dto;

import com.lms.model.Role;
import jakarta.validation.constraints.NotBlank;

public class AuthDtos {

    public record LoginRequest(@NotBlank String email, @NotBlank String senha) {}

    public record LoginResponse(String token, Long id, String nome, String email, Role role) {}
}
