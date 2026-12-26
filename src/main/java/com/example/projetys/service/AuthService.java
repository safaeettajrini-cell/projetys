
package com.example.projetys.service;

import com.example.projetys.dto.RegisterRequest;
import com.example.projetys.dto.LoginRequest;
import com.example.projetys.dto.AuthResponse;

import com.example.projetys.entity.User;
import com.example.projetys.entity.Role;

import com.example.projetys.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    // Inscription
    public AuthResponse register(RegisterRequest request) {

        // Vérifier si le username existe déjà
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username déjà utilisé");
        }

        // Vérifier si l'email existe déjà
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email déjà utilisé");
        }

        // Créer le nouvel utilisateur
        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.USER)
                .build();

        // Enregistrer l'utilisateur dans MariaDB
        userRepository.save(user);

        // Générer le token JWT
        String token = jwtService.generateToken(user.getUsername());

        return new AuthResponse(
                token,
                "Bearer",
                user.getUsername()
        );
    }

    // Connexion
    public AuthResponse login(LoginRequest request) {

        // Rechercher l'utilisateur
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() ->
                        new RuntimeException("Utilisateur introuvable")
                );

        // Vérifier le mot de passe
        if (!passwordEncoder.matches(
                request.getPassword(),
                user.getPassword())) {

            throw new RuntimeException("Mot de passe incorrect");
        }

        // Générer le token JWT
        String token = jwtService.generateToken(user.getUsername());

        return new AuthResponse(
                token,
                "Bearer",
                user.getUsername()
        );
    }
}
