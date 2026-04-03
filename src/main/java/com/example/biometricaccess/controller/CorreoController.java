package com.example.biometricaccess.controller;

import com.example.biometricaccess.model.Usuario;
import com.example.biometricaccess.service.CorreoMasivoService;
import com.example.biometricaccess.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.security.core.Authentication;

@Controller
@RequiredArgsConstructor
@RequestMapping("/correos")
public class CorreoController {

    private final CorreoMasivoService correoMasivoService;
    private final UsuarioService usuarioService;

    @GetMapping
    public String modulo(@RequestParam(required = false) String ok,
                         @RequestParam(required = false) String error,
                         @RequestParam(required = false) String destino,
                         @RequestParam(required = false) Boolean soloActivos,
                         @RequestParam(required = false) String asunto,
                         @RequestParam(required = false) String mensaje,
                         Model model,
                         Authentication authentication) {
        cargarBase(model, authentication);
        model.addAttribute("ok", ok);
        model.addAttribute("error", error);
        model.addAttribute("destino", destino == null || destino.isBlank() ? "TODOS" : destino);
        model.addAttribute("soloActivos", soloActivos == null || soloActivos);
        model.addAttribute("asunto", asunto);
        model.addAttribute("mensaje", mensaje);
        model.addAttribute("resumen", correoMasivoService.obtenerResumenDestinatarios());
        model.addAttribute("destinosDisponibles", new String[]{"TODOS", "USUARIOS", "VISITANTES"});
        return "correos";
    }

    @PostMapping("/enviar")
    public String enviar(@RequestParam String destino,
                         @RequestParam(defaultValue = "true") boolean soloActivos,
                         @RequestParam String asunto,
                         @RequestParam String mensaje,
                         Authentication authentication) {
        try {
            int enviados = correoMasivoService.enviarCorreoMasivo(destino, soloActivos, asunto, mensaje);
            Usuario usuario = usuarioService.obtenerPorUsername(authentication.getName());
            return "redirect:/correos?ok=enviado%3A" + enviados;
        } catch (RuntimeException ex) {
            return "redirect:/correos?error=" + normalizarMensaje(ex.getMessage())
                    + "&destino=" + destino
                    + "&soloActivos=" + soloActivos
                    + "&asunto=" + normalizarMensaje(asunto)
                    + "&mensaje=" + normalizarMensaje(mensaje);
        }
    }

    private void cargarBase(Model model, Authentication authentication) {
        Usuario usuario = usuarioService.obtenerPorUsername(authentication.getName());
        model.addAttribute("activeMenu", "correos");
        model.addAttribute("nombreUsuario", usuario.getNombres() + " " + usuario.getApellidos());
        model.addAttribute("rolUsuario", usuario.getRol().getNombre());
    }

    private String normalizarMensaje(String valor) {
        return valor == null ? "" : valor.replace(" ", "%20").replace("\n", "%0A");
    }
}


