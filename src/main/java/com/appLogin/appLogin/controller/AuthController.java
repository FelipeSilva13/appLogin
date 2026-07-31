package com.appLogin.appLogin.controller;

import java.util.Arrays;
import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.appLogin.appLogin.model.User;
import com.appLogin.appLogin.service.JwtService;
import com.appLogin.appLogin.service.UserService;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseCookie;

@Controller
public class AuthController {
    private final UserService userService;
    private final JwtService jwtService;

    public AuthController(UserService userService, JwtService jwtService) {
        this.userService = userService;
        this.jwtService = jwtService;
    }

    @GetMapping("/")
    public String index() {
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @PostMapping("/register")
    public String doRegister(@RequestParam String email, @RequestParam String password, Model model) {
        if (!userService.isValidEmail(email) || !StringUtils.hasText(password) || password.length() < 8) {
            model.addAttribute("error", "Informe um e-mail válido e uma senha com no mínimo 8 caracteres.");
            return "register";
        }

        boolean ok = userService.register(email, password);
        if (!ok) {
            model.addAttribute("error", "E-mail já cadastrado ou dados inválidos.");
            return "register";
        }

        model.addAttribute("message", "Cadastro realizado com sucesso. Faça login para continuar.");
        return "login";
    }

    @PostMapping("/login")
    public String doLogin(@RequestParam String email, @RequestParam String password, HttpServletResponse response, Model model) {
        Optional<User> user = userService.authenticate(email, password);
        if (user.isEmpty()) {
            model.addAttribute("error", "Credenciais inválidas.");
            return "login";
        }

        String token = jwtService.generateToken(user.get().getEmail());
        addAuthCookie(response, token);
        return "redirect:/home";
    }

    @GetMapping("/home")
    public String home(HttpServletRequest request, Model model) {
        String email = getAuthenticatedEmail(request);
        if (email == null) {
            return "redirect:/login";
        }
        model.addAttribute("email", email);
        return "home";
    }

    @GetMapping("/logout")
    public String logout(HttpServletResponse response) {
        clearAuthCookie(response);
        return "redirect:/login";
    }

    private String getAuthenticatedEmail(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }

        Optional<Cookie> authCookie = Arrays.stream(cookies)
                .filter(cookie -> "AUTH_TOKEN".equals(cookie.getName()))
                .findFirst();

        if (authCookie.isEmpty()) {
            return null;
        }

        String token = authCookie.get().getValue();
        if (!jwtService.isTokenValid(token)) {
            return null;
        }

        return jwtService.extractSubject(token);
    }

    private void addAuthCookie(HttpServletResponse response, String token) {
        response.addHeader("Set-Cookie", ResponseCookie.from("AUTH_TOKEN", token)
                .httpOnly(true)
                .sameSite("Lax")
                .path("/")
                .maxAge(java.time.Duration.ofMillis(jwtService.getExpirationMillis()))
                .build()
                .toString());
    }

    private void clearAuthCookie(HttpServletResponse response) {
        response.addHeader("Set-Cookie", ResponseCookie.from("AUTH_TOKEN", "")
                .httpOnly(true)
                .sameSite("Lax")
                .path("/")
                .maxAge(0)
                .build()
                .toString());
    }
}
