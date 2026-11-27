package com.f7league.f7league_api.controller;

import com.f7league.f7league_api.model.LoginRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;

@RestController
public class AuthController {

    private static final String ADMIN_PASSWORD = "fsiete";

    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody LoginRequest request, HttpSession session) {
        if (ADMIN_PASSWORD.equals(request.getPassword())) {
            session.setAttribute("admin", true);
            return ResponseEntity.ok("Ingreso correcto.");
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Contraseña incorrecta.");
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout(HttpSession session) {
        session.invalidate();
        return ResponseEntity.ok("Sesión cerrada.");
    }

    @GetMapping("/session")
    public boolean isAdmin(HttpSession session) {
        return session.getAttribute("admin") != null;
    }
}