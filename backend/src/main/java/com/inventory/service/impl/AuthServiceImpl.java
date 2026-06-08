package com.inventory.service.impl;

import com.inventory.dto.request.LoginRequest;
import com.inventory.dto.response.AuthResponse;
import com.inventory.entity.User;
import com.inventory.security.JwtService;
import com.inventory.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
import org.springframework.stereotype.Service;

@Service @RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authManager;
    private final JwtService jwtService;

    @Override
    public AuthResponse login(LoginRequest r) {
        var auth = authManager.authenticate(
            new UsernamePasswordAuthenticationToken(r.getEmail(), r.getPassword()));
        User user = (User) auth.getPrincipal();
        String token = jwtService.generateToken(user);
        return AuthResponse.builder()
            .token(token).tokenType("Bearer")
            .email(user.getEmail()).name(user.getName())
            .role(user.getRole().getName()).build();
    }
}
