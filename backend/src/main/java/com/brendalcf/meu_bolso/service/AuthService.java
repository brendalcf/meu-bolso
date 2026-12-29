package com.brendalcf.meu_bolso.service;

import com.brendalcf.meu_bolso.dto.RegisterRequest;
import com.brendalcf.meu_bolso.dto.UserResponse;
import com.brendalcf.meu_bolso.entity.User;
import com.brendalcf.meu_bolso.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import com.brendalcf.meu_bolso.dto.LoginRequest;
import com.brendalcf.meu_bolso.dto.LoginResponse;
import com.brendalcf.meu_bolso.security.JwtConfig;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;

import java.time.Instant;
import java.util.List;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
public class AuthService {

    private final UserRepository userRepository;
private final PasswordEncoder passwordEncoder;
private final JwtEncoder jwtEncoder;
private final String dummyPasswordHash;

public AuthService(
        UserRepository userRepository,
        PasswordEncoder passwordEncoder,
        JwtEncoder jwtEncoder) {

    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
    this.jwtEncoder = jwtEncoder;
    this.dummyPasswordHash = passwordEncoder.encode("dummy-password");
}
    public LoginResponse login(LoginRequest request) {
    String email = request.email().strip()
            .toLowerCase(Locale.ROOT);

    if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
        throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Invalid credentials"
        );
    }

    User user = userRepository
            .findByEmailIgnoreCase(email)
            .orElse(null);

    String passwordHash = user != null
            ? user.getPasswordHash()
            : dummyPasswordHash;

    boolean validPassword = passwordEncoder.matches(
            request.password(),
            passwordHash
    );

    if (user == null || !validPassword) {
        throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Invalid credentials"
        );
    }

    Instant now = Instant.now();
    long expiresIn = 3600;

    JwtClaimsSet claims = JwtClaimsSet.builder()
            .issuer(JwtConfig.ISSUER)
            .audience(List.of(JwtConfig.AUDIENCE))
            .issuedAt(now)
            .expiresAt(now.plusSeconds(expiresIn))
            .subject(user.getId().toString())
            .build();

    JwsHeader header = JwsHeader
            .with(MacAlgorithm.HS256)
            .build();

    String token = jwtEncoder.encode(
            JwtEncoderParameters.from(header, claims)
    ).getTokenValue();

    return new LoginResponse(token, "Bearer", expiresIn);
}

public UserResponse getCurrentUser(Long userId) {
    User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED
            ));

    return new UserResponse(
            user.getId(),
            user.getName(),
            user.getEmail()
    );
}
    public UserResponse register(RegisterRequest request) {
        String email = request.email().strip()
                .toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email already registered"
            );
        }

        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Password exceeds the maximum length"
            );
        }

        User user = new User(
                request.name().strip(),
                email,
                passwordEncoder.encode(request.password())
        );

        try {
            User savedUser = userRepository.saveAndFlush(user);

            return new UserResponse(
                    savedUser.getId(),
                    savedUser.getName(),
                    savedUser.getEmail()
            );
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Unable to register user"
            );
        }
    }
}
