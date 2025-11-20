package org.task1.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.task1.dto.Credentials;
import org.task1.dto.TokenResponse;
import org.task1.entity.User;
import org.task1.exception.UsernameAlreadyExistsException;
import org.task1.repository.UserRepository;
import org.task1.jwt.JwtUtils;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public TokenResponse register(Credentials credentials) {
        if (userRepository.existsByUsername(credentials.getUsername())) {
            throw new UsernameAlreadyExistsException("Username already exists");
        }

        User user = new User();
        user.setUsername(credentials.getUsername());
        user.setPasswordHash(passwordEncoder.encode(credentials.getPassword()));
        userRepository.save(user);

        // Сразу генерируем токен — как будто пользователь уже залогинился
        String token = jwtUtils.generateJwtToken(user.getUsername());

        return new TokenResponse(token, user.getUsername());
    }

    public TokenResponse login(Credentials credentials) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        credentials.getUsername(),
                        credentials.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String token = jwtUtils.generateJwtToken(authentication.getName());

        return new TokenResponse(token, credentials.getUsername());
    }
}
