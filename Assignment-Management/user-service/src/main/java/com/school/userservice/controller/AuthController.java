package com.school.userservice.controller;

import com.school.userservice.dto.LoginRequest;
import com.school.userservice.dto.LoginResponse;
import com.school.userservice.dto.RegisterRequest;
import com.school.userservice.entity.User;
import com.school.userservice.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public User register(@RequestBody RegisterRequest request) {
        return userService.register(request);
    }

    @PostMapping("/login")
    public LoginResponse login(@RequestBody LoginRequest request) {
        return userService.login(request);
    }

    @GetMapping("/users/{id}/role")
    public String getUserRole(@PathVariable Long id) {
        return userService.getRoleById(id);
    }
}
