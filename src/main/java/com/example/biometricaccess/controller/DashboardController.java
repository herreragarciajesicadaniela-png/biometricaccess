package com.example.biometricaccess.controller;

import com.example.biometricaccess.model.Usuario;
import com.example.biometricaccess.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class DashboardController {

    private final UsuarioService usuarioService;

    @GetMapping("/dashboard")
    public String dashboard(Model model, Authentication authentication) {
        String username = authentication.getName();
        Usuario usuario = usuarioService.obtenerPorUsername(username);

        model.addAttribute("activeMenu", "dashboard");
        model.addAttribute("usuario", usuario);
        model.addAttribute("nombreUsuario", usuario.getNombres() + " " + usuario.getApellidos());
        model.addAttribute("rolUsuario", usuario.getRol().getNombre());

        return "dashboard"; // templates/dashboard.html
    }
}



