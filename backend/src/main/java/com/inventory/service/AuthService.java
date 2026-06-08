package com.inventory.service;
import com.inventory.dto.request.LoginRequest;
import com.inventory.dto.response.AuthResponse;
public interface AuthService { AuthResponse login(LoginRequest r); }
