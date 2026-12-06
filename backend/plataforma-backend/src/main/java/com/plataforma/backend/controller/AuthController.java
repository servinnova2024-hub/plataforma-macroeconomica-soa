
package com.plataforma.backend.controller;

import java.util.Map;
import java.util.Objects;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final String USUARIO = "admin";
    private static final String CONTRASENA = "Macrodata2026*";

    public record LoginRequest(String usuario, String contrasena) {}

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(
            @RequestBody LoginRequest datos) {

        if (datos == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("mensaje", "Datos incompletos"));
        }

        boolean usuarioCorrecto =
                Objects.equals(USUARIO, datos.usuario());

        boolean contrasenaCorrecta =
                Objects.equals(CONTRASENA, datos.contrasena());

        if (usuarioCorrecto && contrasenaCorrecta) {
            return ResponseEntity.ok(
                    Map.of("mensaje", "Inicio de sesión exitoso")
            );
        }

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("mensaje", "Usuario o contraseña incorrectos"));
    }
}
