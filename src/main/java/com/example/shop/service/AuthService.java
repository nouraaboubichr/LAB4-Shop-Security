package com.example.shop.service;

import com.example.shop.dto.*;
import com.example.shop.entity.User;
import com.example.shop.repository.UserRepository;
import com.example.shop.security.JwtUtil;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
public class AuthService {
    private final UserRepository repo;
    private final PasswordEncoder encoder;
    private final AuthenticationManager manager;
    private final JwtUtil jwt;
    public AuthService(UserRepository repo,PasswordEncoder encoder,AuthenticationManager manager,JwtUtil jwt){
        this.repo=repo;this.encoder=encoder;this.manager=manager;this.jwt=jwt;
    }
    @Transactional public UserResponse register(RegisterRequest req){
        if(req.role()!=null && !"USER".equalsIgnoreCase(req.role()))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Inscription publique réservée au rôle USER");
        if(req.password().getBytes(StandardCharsets.UTF_8).length>72)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Mot de passe limité à 72 octets");
        String email=req.email().toLowerCase(Locale.ROOT);
        if(repo.existsByUsername(req.username())||repo.existsByEmail(email))
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Nom d'utilisateur ou email déjà utilisé");
        User saved=repo.saveAndFlush(new User(req.username(),email,encoder.encode(req.password()),"USER"));
        return new UserResponse(saved.getId(),saved.getUsername(),saved.getEmail(),saved.getRole());
    }
    public JwtResponse login(LoginRequest req){
        var auth=manager.authenticate(new UsernamePasswordAuthenticationToken(req.username(),req.password()));
        return issue(auth);
    }
    public JwtResponse refresh(String header,Authentication auth){
        if(header==null||!header.startsWith("Bearer "))
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Token Bearer requis");
        if(!jwt.canRefresh(header.substring(7)))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Rafraîchissement uniquement à proximité de l'expiration");
        return issue(auth);
    }
    private JwtResponse issue(Authentication auth){
        String role=auth.getAuthorities().iterator().next().getAuthority().replaceFirst("^ROLE_","");
        return new JwtResponse(jwt.generateToken(auth.getName(),role),"Bearer",jwt.expiresInSeconds());
    }
}
