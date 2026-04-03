package com.example.biometricaccess.controller;

import com.example.biometricaccess.model.Usuario;
import com.example.biometricaccess.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Controller
@RequiredArgsConstructor
@RequestMapping("/primer-acceso")
public class PrimerAccesoController {

    private final UsuarioService usuarioService;

    @GetMapping
    public String formulario(Authentication authentication,
                             @RequestParam(required = false) String error,
                             @RequestParam(required = false) String ok,
                             Model model) {
        Usuario usuario = usuarioService.obtenerPorUsername(authentication.getName());
        if (!Boolean.TRUE.equals(usuario.getDebeCambiarPassword())) {
            return "redirect:/dashboard";
        }
        model.addAttribute("usuario", usuario);
        model.addAttribute("error", error);
        model.addAttribute("ok", ok);
        return "primer_acceso";
    }

    @PostMapping
    public String cambiarPassword(Authentication authentication,
                                  @RequestParam String nuevaPassword,
                                  @RequestParam String confirmarPassword) {
        if (!nuevaPassword.equals(confirmarPassword)) {
            return "redirect:/primer-acceso?error=Las%20contrasenas%20no%20coinciden.";
        }

        try {
            usuarioService.cambiarPasswordPrimerIngreso(authentication.getName(), nuevaPassword);
            return "redirect:/dashboard?ok=primer-acceso";
        } catch (RuntimeException ex) {
            return "redirect:/primer-acceso?error=" + URLEncoder.encode(ex.getMessage(), StandardCharsets.UTF_8);
        }
    }
}
