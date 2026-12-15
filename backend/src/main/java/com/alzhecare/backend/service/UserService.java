package com.alzhecare.backend.service;

import java.time.LocalDateTime;
import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.alzhecare.backend.dto.request.PasswordChangeRequest;
import com.alzhecare.backend.dto.request.PasswordVerificationRequest;
import com.alzhecare.backend.dto.request.ProfileUpdateRequest;
import com.alzhecare.backend.dto.response.AuthResponse;
import com.alzhecare.backend.dto.response.PasswordVerificationResponse;
import com.alzhecare.backend.dto.response.UserResponse;
import com.alzhecare.backend.exception.DuplicateEmailException;
import com.alzhecare.backend.exception.InvalidCredentialsException;
import com.alzhecare.backend.model.User;
import com.alzhecare.backend.repository.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    public UserService(
        UserRepository userRepository,
        JwtService jwtService,
        PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public UserResponse getProfile(User user) {
        return UserResponse.fromEntity(user);
    }

    @Transactional
    public AuthResponse updateProfile(
        User user,
        ProfileUpdateRequest request
    ) {
        String correo = normalizeEmail(request.correoElectronico());

        if (!correo.equals(normalizeEmail(user.getCorreoElectronico()))
            && userRepository.existsByCorreoElectronico(correo)) {
            throw new DuplicateEmailException();
        }

        user.setNombre(request.nombre().trim());
        user.setApellidos(request.apellidos().trim());
        user.setCorreoElectronico(correo);

        User updatedUser = userRepository.save(user);

        String newToken = jwtService.generateToken(
            updatedUser.getCorreoElectronico()
        );

        return new AuthResponse(
            newToken,
            "Bearer",
            UserResponse.fromEntity(updatedUser)
        );
    }

    @Transactional
    public PasswordVerificationResponse verifyPassword(
            User user,
            PasswordVerificationRequest request) {

        LocalDateTime ahora = LocalDateTime.now();

        if (user.getBloqueadoHasta() != null) {

            if (ahora.isBefore(user.getBloqueadoHasta())) {
                return new PasswordVerificationResponse(
                        false,
                        "Has superado el número máximo de intentos. "
                                + "La verificación está bloqueada temporalmente.",
                        0,
                        true);
            }

            user.setIntentosVerificacionFallidos(0);
            user.setBloqueadoHasta(null);
        }

        boolean verified = passwordEncoder.matches(
                request.contrasenaActual(),
                user.getContrasenaHash());

        if (!verified) {

            int nuevosIntentos = user.getIntentosVerificacionFallidos() + 1;
            user.setIntentosVerificacionFallidos(nuevosIntentos);

            if (nuevosIntentos >= 3) {
                user.setBloqueadoHasta(ahora.plusMinutes(5));

                userRepository.save(user);

                return new PasswordVerificationResponse(
                        false,
                        "Has superado el número máximo de intentos. "
                                + "La verificación estará bloqueada durante 5 minutos.",
                        0,
                        true);
            }

            userRepository.save(user);

            int restantes = 3 - nuevosIntentos;

            return new PasswordVerificationResponse(
                    false,
                    "La contraseña actual es incorrecta.",
                    restantes,
                    false);
        }

        user.setIntentosVerificacionFallidos(0);
        user.setBloqueadoHasta(null);

        userRepository.save(user);

        return new PasswordVerificationResponse(
                true,
                "Contraseña verificada correctamente.",
                3,
                false);
    }

    @Transactional
    public void changePassword(
            User user,
            PasswordChangeRequest request) {
        if (!passwordEncoder.matches(
                request.contrasenaActual(),
                user.getContrasenaHash())) {
            throw new InvalidCredentialsException();
        }

        String newPasswordHash = passwordEncoder.encode(
                request.nuevaContrasena());

        user.setContrasenaHash(newPasswordHash);

        userRepository.save(user);
    }

    private String normalizeEmail(String correo) {
        return correo.trim().toLowerCase(Locale.ROOT);
    }

    @Transactional
    public void deleteAccount(User user) {

        User usuarioActual = userRepository.findById(user.getIdUsuario())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "El usuario no existe."));

        userRepository.delete(usuarioActual);
    }
}