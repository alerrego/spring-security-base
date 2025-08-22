package com.alito.api.auth;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.alito.api.auth.dto.AuthResponse;
import com.alito.api.auth.dto.LoginRequest;
import com.alito.api.auth.dto.RegisterRequest;
import com.alito.api.jwt.JwtService;
import com.alito.api.user.Rol;
import com.alito.api.user.User;
import com.alito.api.user.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
        UserDetails user = userRepository.findByUsername(request.getUsername()).orElseThrow();
        String token = jwtService.getToken(user);
        return AuthResponse.builder()
        .token(token)
        .build();
    }

    public AuthResponse register(RegisterRequest request) {
        User usuario = User.builder()
            .username(request.getUsername())
            .email(request.getEmail())
            .nombre(request.getNombre())
            .password(passwordEncoder.encode(request.getPassword()))
            .rol(Rol.USER)
            .build();

        userRepository.save(usuario);

        return AuthResponse.builder()
            .token(jwtService.getToken(usuario))
            .build();

    }
}
