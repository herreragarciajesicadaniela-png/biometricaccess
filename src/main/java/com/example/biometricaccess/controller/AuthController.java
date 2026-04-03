package com.example.biometricaccess.controller;

import com.example.biometricaccess.model.Usuario;
import com.example.biometricaccess.service.CorreoMasivoService;
import com.example.biometricaccess.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UsuarioService usuarioService;
    private final CorreoMasivoService correoMasivoService;

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/recuperar-password")
    public String recuperarPassword(@RequestParam(required = false) String ok,
                                    @RequestParam(required = false) String error,
                                    Model model) {
        model.addAttribute("ok", ok);
        model.addAttribute("error", error);
        return "recuperar_password";
    }

    @PostMapping("/recuperar-password")
    public String procesarRecuperacion(@RequestParam String acceso) {
        try {
            UsuarioService.RecuperacionPasswordResultado resultado = usuarioService.generarNuevaClaveTemporalPorAcceso(acceso);
            Usuario usuario = resultado.usuario();
            correoMasivoService.enviarRecuperacionPassword(
                    usuario.getEmail(),
                    usuario.getNombres() + " " + usuario.getApellidos(),
                    usuario.getUsername(),
                    resultado.claveTemporal()
            );
            return "redirect:/recuperar-password?ok=Se%20ha%20enviado%20una%20nueva%20clave%20temporal%20al%20correo%20registrado.";
        } catch (RuntimeException ex) {
            return "redirect:/recuperar-password?error=" + ex.getMessage().replace(" ", "%20");
        }
    }
}
