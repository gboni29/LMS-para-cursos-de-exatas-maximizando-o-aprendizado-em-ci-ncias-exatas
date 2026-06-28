package com.lms.controller;

import com.lms.dto.AuthDtos.LoginRequest;
import com.lms.dto.AuthDtos.LoginResponse;
import com.lms.model.User;
import com.lms.repository.UserRepository;
import com.lms.security.AppUserDetails;
import com.lms.security.JwtUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.email(), request.senha()));
        } catch (BadCredentialsException e) {
            throw new IllegalArgumentException("E-mail ou senha inválidos");
        }

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new IllegalArgumentException("E-mail ou senha inválidos"));

        String token = jwtUtil.generateToken(new AppUserDetails(user));
        return ResponseEntity.ok(new LoginResponse(token, user.getId(), user.getNome(), user.getEmail(), user.getRole()));
    }
}
