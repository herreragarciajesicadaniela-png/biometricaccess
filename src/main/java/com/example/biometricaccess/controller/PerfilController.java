package com.example.biometricaccess.controller;

import com.example.biometricaccess.model.Usuario;
import com.example.biometricaccess.service.CarnetGeneratorService;
import com.example.biometricaccess.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

@Controller
@RequiredArgsConstructor
@RequestMapping("/perfil")
public class PerfilController {

    private final UsuarioService usuarioService;
    private final CarnetGeneratorService carnetGeneratorService;

    @GetMapping
    public String perfil(@RequestParam(required = false) String ok,
                         @RequestParam(required = false) String error,
                         Authentication authentication,
                         Model model) {
        Usuario usuario = usuarioService.obtenerPorUsername(authentication.getName());
        model.addAttribute("activeMenu", "perfil");
        model.addAttribute("nombreUsuario", usuario.getNombres() + " " + usuario.getApellidos());
        model.addAttribute("rolUsuario", usuario.getRol().getNombre());
        model.addAttribute("usuario", usuario);
        model.addAttribute("ok", ok);
        model.addAttribute("error", error);
        return "perfil";
    }

    @PostMapping
    public String actualizarPerfil(@RequestParam String nombres,
                                   @RequestParam String apellidos,
                                   @RequestParam(required = false) String telefono,
                                   @RequestParam(required = false) String password,
                                   @RequestParam(required = false) String confirmarPassword,
                                   @RequestParam(required = false) MultipartFile fotoArchivo,
                                   @RequestParam(required = false) String fotoCapturada,
                                   Authentication authentication) {
        if (password != null && !password.isBlank() && !password.equals(confirmarPassword)) {
            return "redirect:/perfil?error=Las%20contrasenas%20no%20coinciden.";
        }

        try {
            Usuario actualizado = usuarioService.actualizarPerfilPropio(authentication.getName(), nombres, apellidos, telefono, password, fotoArchivo, fotoCapturada);
            return "redirect:/perfil?ok=actualizado";
        } catch (RuntimeException ex) {
            return "redirect:/perfil?error=" + normalizarMensaje(ex.getMessage());
        }
    }

    @GetMapping("/carnet/pdf")
    public ResponseEntity<?> descargarCarnet(Authentication authentication) {
        Usuario usuario = usuarioService.obtenerPorUsername(authentication.getName());
        try {
            Path pdfPath = carnetGeneratorService.generarCarnetPdf(usuario);
            Resource resource = new FileSystemResource(pdfPath);
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_PDF)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + pdfPath.getFileName() + "\"")
                    .body(resource);
        } catch (RuntimeException ex) {
            return ResponseEntity.status(302)
                    .location(URI.create("/perfil?error=" + normalizarMensaje(ex.getMessage())))
                    .build();
        }
    }

    private String normalizarMensaje(String mensaje) {
        return URLEncoder.encode(mensaje == null ? "" : mensaje, StandardCharsets.UTF_8);
    }
}


