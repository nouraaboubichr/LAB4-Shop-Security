package com.example.shop.controller;

import com.example.shop.dto.*;
import com.example.shop.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/auth")
public class AuthController {
    private final AuthService service;
    public AuthController(AuthService service){this.service=service;}
    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest req){
        return ResponseEntity.status(HttpStatus.CREATED).body(service.register(req));
    }
    @PostMapping("/login")
    public JwtResponse login(@Valid @RequestBody LoginRequest req){return service.login(req);}
    @PostMapping("/refresh")
    public JwtResponse refresh(@RequestHeader(value="Authorization",required=false) String header,Authentication auth){
        return service.refresh(header,auth);
    }
}
