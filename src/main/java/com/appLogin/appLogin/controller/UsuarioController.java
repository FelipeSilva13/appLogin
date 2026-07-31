package com.appLogin.appLogin.controller;

import java.util.Map;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.appLogin.appLogin.model.User;
import com.appLogin.appLogin.service.JwtService;
import com.appLogin.appLogin.service.UserService;

@RestController
@RequestMapping("/api/auth")
public class UsuarioController {

    private final UserService userService;
    private final JwtService jwtService;

    public UsuarioController(UserService userService, JwtService jwtService) {
        this.userService = userService;
        this.jwtService = jwtService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> payload) {
        String email = payload.get("email");
        String password = payload.get("password");

        if (!userService.isValidEmail(email) || !StringUtils.hasText(password) || password.length() < 8) {
            return ResponseEntity.badRequest().body(Map.of("message", "E-mail e senha são obrigatórios e a senha deve ter ao menos 8 caracteres."));
        }

        boolean created = userService.register(email, password);
        if (!created) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", "E-mail já cadastrado ou dados inválidos."));
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message", "Usuário cadastrado com sucesso."));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> payload) {
        String email = payload.get("email");
        String password = payload.get("password");

        Optional<User> user = userService.authenticate(email, password);
        if (user.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Credenciais inválidas."));
        }

        String token = jwtService.generateToken(user.get().getEmail());
        return ResponseEntity.ok(Map.of("token", token, "email", user.get().getEmail()));
    }
}
