package com.alzhecare.backend.service;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.alzhecare.backend.dto.request.LoginRequest;
import com.alzhecare.backend.dto.request.RegisterRequest;
import com.alzhecare.backend.dto.response.AuthResponse;
import com.alzhecare.backend.dto.response.UserResponse;
import com.alzhecare.backend.exception.DuplicateEmailException;
import com.alzhecare.backend.exception.InvalidCredentialsException;
import com.alzhecare.backend.model.User;
import com.alzhecare.backend.model.UserRole;
import com.alzhecare.backend.repository.UserRepository;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
        UserRepository userRepository,
        PasswordEncoder passwordEncoder,
        JwtService jwtService
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {

        String correo = normalizeEmail(request.correoElectronico());

        if (userRepository.existsByCorreoElectronico(correo)) {
            throw new DuplicateEmailException();
        }

        if (request.contrasena().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException(
                "La contraseña no puede superar los 72 bytes"
            );
        }

        User user = new User();

        user.setNombre(request.nombre().trim());
        user.setApellidos(request.apellidos().trim());
        user.setCorreoElectronico(correo);
        user.setContrasenaHash(
            passwordEncoder.encode(request.contrasena())
        );
        
        if (request.rol() != UserRole.PATIENT
                && request.rol() != UserRole.CAREGIVER) {
            throw new IllegalArgumentException(
                    "El rol seleccionado no está permitido para el registro.");
        }

        user.setRol(request.rol());

        User savedUser = userRepository.save(user);

        return createAuthResponse(savedUser);
    }

    @Transactional(readOnly = true)
    public AuthResponse authenticate(LoginRequest request) {

        String correo = normalizeEmail(request.correoElectronico());

        User user = userRepository.findByCorreoElectronico(correo)
            .orElseThrow(() -> new InvalidCredentialsException());

        if (request.contrasena().getBytes(StandardCharsets.UTF_8).length > 72
            || !passwordEncoder.matches(
                request.contrasena(),
                user.getContrasenaHash()
            )) {
            throw new InvalidCredentialsException();
        }

        return createAuthResponse(user);
    }

    private AuthResponse createAuthResponse(User user) {
        String token = jwtService.generateToken(
            user.getCorreoElectronico()
        );

        return new AuthResponse(
            token,
            "Bearer",
            UserResponse.fromEntity(user)
        );
    }

    private String normalizeEmail(String correo) {
        return correo.trim().toLowerCase(Locale.ROOT);
    }
}