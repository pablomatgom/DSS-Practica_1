package dss.practicas.practica_1.controller;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Permite a la app comprobar unas credenciales y saber qué roles tienen.
 * Requiere autenticación (regla por defecto de SecurityConfig): con credenciales
 * incorrectas o sin ellas responde 401, antes de llegar aquí.
 */
@RestController
@RequestMapping("/api/me")
public class AuthApiController {

    /** Respuesta JSON: {"username":"admin","roles":["ADMIN"]} */
    public record UserInfo(String username, List<String> roles) { }

    @GetMapping
    public UserInfo me(Authentication authentication) {
        // Solo los roles (ROLE_*). Spring Security 7 añade además autoridades que no
        // son roles, como FACTOR_PASSWORD, que indican cómo se autenticó el usuario.
        List<String> roles = authentication.getAuthorities().stream()
                .map(a -> a.getAuthority())
                .filter(a -> a.startsWith("ROLE_"))
                .map(a -> a.substring("ROLE_".length()))
                .toList();
        return new UserInfo(authentication.getName(), roles);
    }
}
