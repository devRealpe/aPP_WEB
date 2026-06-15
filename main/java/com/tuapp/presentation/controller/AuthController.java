package com.tuapp.presentation.controller;

import com.tuapp.application.dto.AuthResponse;
import com.tuapp.application.dto.LoginRequest;
import com.tuapp.application.dto.RegisterRequest;
import com.tuapp.application.usecase.LoginUseCase;
import com.tuapp.application.usecase.RegisterUseCase;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;

@Controller
@RequestMapping("/auth")
public class AuthController {

    private final LoginUseCase loginUseCase;
    private final RegisterUseCase registerUseCase;
    private final long jwtExpirationMs;
    private final boolean authCookieSecure;
    private final String authCookieSameSite;

    public AuthController(LoginUseCase loginUseCase,
                          RegisterUseCase registerUseCase,
                          @Value("${app.jwt.expiration-ms}") long jwtExpirationMs,
                          @Value("${app.auth.cookie-secure:false}") boolean authCookieSecure,
                          @Value("${app.auth.cookie-same-site:Lax}") String authCookieSameSite) {
        this.loginUseCase = loginUseCase;
        this.registerUseCase = registerUseCase;
        this.jwtExpirationMs = jwtExpirationMs;
        this.authCookieSecure = authCookieSecure;
        this.authCookieSameSite = authCookieSameSite;
    }

    @GetMapping("/login")
    public String loginPage(Model model) {
        if (!model.containsAttribute("loginRequest")) {
            model.addAttribute("loginRequest", new LoginRequest());
        }
        return "login";
    }

    @PostMapping("/login")
    public String login(@Valid @ModelAttribute("loginRequest") LoginRequest request,
                        BindingResult bindingResult,
                        HttpServletResponse response,
                        Model model) {

        if (bindingResult.hasErrors()) {
            return "login";
        }

        try {
            AuthResponse authResponse = loginUseCase.execute(request);

            response.addHeader(HttpHeaders.SET_COOKIE, buildAuthCookie(authResponse.getToken(), calculateCookieMaxAgeSeconds()).toString());

            return "redirect:/dashboard";

        } catch (Exception e) {
            model.addAttribute("error", "Usuario o contraseña incorrectos");
            return "login";
        }
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        if (!model.containsAttribute("registerRequest")) {
            model.addAttribute("registerRequest", new RegisterRequest());
        }
        return "register";
    }

@PostMapping("/register")
public String register(@Valid @ModelAttribute("registerRequest") RegisterRequest request,
                       BindingResult bindingResult,
                       Model model) {
    if (bindingResult.hasErrors()) {
        return "register";
    }

    try {
        registerUseCase.execute(request);
        return "redirect:/auth/login?registered=true";

    } catch (IllegalArgumentException e) {
        model.addAttribute("error", e.getMessage());
        return "register";

    } catch (Exception e) {
        e.printStackTrace();
        model.addAttribute("error", "Ocurrió un error interno al registrar el usuario.");
        return "register";
    }
}

    @GetMapping("/logout")
    public String logout(HttpServletResponse response) {
        response.addHeader(HttpHeaders.SET_COOKIE, buildAuthCookie("", 0).toString());

        return "redirect:/auth/login?logout=true";
    }

    private ResponseCookie buildAuthCookie(String token, int maxAgeSeconds) {
        return ResponseCookie.from("jwt", token)
                .httpOnly(true)
                .secure(authCookieSecure)
                .path("/")
                .sameSite(authCookieSameSite)
                .maxAge(Duration.ofSeconds(maxAgeSeconds))
                .build();
    }

    private int calculateCookieMaxAgeSeconds() {
        return Math.toIntExact(Duration.ofMillis(jwtExpirationMs).getSeconds());
    }
}