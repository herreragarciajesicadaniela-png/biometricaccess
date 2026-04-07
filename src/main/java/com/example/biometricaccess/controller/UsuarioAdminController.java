package com.example.biometricaccess.controller;

import com.example.biometricaccess.model.Usuario;
import com.example.biometricaccess.service.CarnetGeneratorService;
import com.example.biometricaccess.service.CorreoMasivoService;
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
import org.springframework.web.bind.annotation.PathVariable;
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
@RequestMapping("/usuarios")
public class UsuarioAdminController {

    private final UsuarioService usuarioService;
    private final CarnetGeneratorService carnetGeneratorService;
    private final CorreoMasivoService correoMasivoService;

    @GetMapping
    public String modulo(@RequestParam(required = false) String filtro,
                         @RequestParam(required = false) String modo,
                         @RequestParam(required = false) Integer id,
                         @RequestParam(required = false) String ok,
                         @RequestParam(required = false) String username,
                         @RequestParam(required = false) String claveTemporal,
                         @RequestParam(required = false) String error,
                         Model model,
                         Authentication authentication) {
        cargarBase(model, authentication);
        cargarRoles(model);
        model.addAttribute("registros", usuarioService.buscar(filtro));
        model.addAttribute("filtro", filtro);
        model.addAttribute("ok", ok);
        model.addAttribute("usernameGenerado", username);
        model.addAttribute("claveTemporalGenerada", claveTemporal);
        model.addAttribute("error", error);

        if ("editar".equalsIgnoreCase(modo) && id != null) {
            Usuario usuario = usuarioService.obtenerPorId(id);
            cargarFormulario(model, usuario, "edicion", usuario.getRol().getNombre(), usuario.getTipoDocumento(),
                    usuario.getNumeroDocumento(), usuario.getNombres(), usuario.getApellidos(),
                    usuario.getTelefono(), usuario.getEstado(), usuario.getUsername(), usuario.getEmail());
        } else {
            cargarFormulario(model, null, "registro", null, "CC", null, null, null, null, "ACTIVO", null, null);
        }

        return "usuarios";
    }

    @PostMapping("/registrar")
    public String registrar(@RequestParam String rol,
                            @RequestParam String tipoDocumento,
                            @RequestParam String numeroDocumento,
                            @RequestParam String nombres,
                            @RequestParam String apellidos,
                            @RequestParam String email,
                            @RequestParam(required = false) String telefono,
                            @RequestParam(required = false) MultipartFile fotoArchivo,
                            @RequestParam(required = false) String fotoCapturada) {
        try {
            UsuarioService.RegistroUsuarioResultado resultado = usuarioService.registrarUsuario(
                    rol, tipoDocumento, numeroDocumento, nombres, apellidos, email, telefono, fotoArchivo, fotoCapturada
            );
            Usuario creado = resultado.usuario();

            try {
                correoMasivoService.enviarCredencialesAcceso(
                        creado.getEmail(),
                        creado.getNombres() + " " + creado.getApellidos(),
                        creado.getUsername(),
                        resultado.claveTemporal()
                );
                return "redirect:/usuarios?ok=registrado&username=" + normalizarMensaje(creado.getUsername());
            } catch (RuntimeException ex) {
                return "redirect:/usuarios?ok=registrado"
                        + "&username=" + normalizarMensaje(creado.getUsername())
                        + "&claveTemporal=" + normalizarMensaje(resultado.claveTemporal())
                        + "&error=" + normalizarMensaje(ex.getMessage());
            }
        } catch (RuntimeException ex) {
            String mensaje = ex.getMessage() == null || ex.getMessage().isBlank()
                    ? "No fue posible completar el registro del usuario."
                    : ex.getMessage();
            return redirigirConError(mensaje);
        }
    }

    @PostMapping("/{id}/editar")
    public String editar(@PathVariable Integer id,
                         @RequestParam String rol,
                         @RequestParam String tipoDocumento,
                         @RequestParam String numeroDocumento,
                         @RequestParam String nombres,
                         @RequestParam String apellidos,
                         @RequestParam String email,
                         @RequestParam(required = false) String telefono,
                         @RequestParam(required = false) MultipartFile fotoArchivo,
                         @RequestParam(required = false) String fotoCapturada,
                         @RequestParam String estado,
                         @RequestParam(required = false) String password,
                         @RequestParam(required = false) String confirmarPassword) {
        if (password != null && !password.isBlank() && !password.equals(confirmarPassword)) {
            return "redirect:/usuarios?modo=editar&id=" + id + "&error=Las%20contrasenas%20no%20coinciden.";
        }

        try {
            usuarioService.actualizarUsuario(id, rol, tipoDocumento, numeroDocumento, nombres, apellidos, email, telefono, estado, password, fotoArchivo, fotoCapturada);
            return "redirect:/usuarios?ok=actualizado";
        } catch (RuntimeException ex) {
            return "redirect:/usuarios?modo=editar&id=" + id + "&error=" + normalizarMensaje(ex.getMessage());
        }
    }

    @PostMapping("/{id}/inactivar")
    public String inactivar(@PathVariable Integer id, Authentication authentication) {
        try {
            usuarioService.inhabilitarUsuario(id, authentication.getName());
            return "redirect:/usuarios?ok=inactivado";
        } catch (RuntimeException ex) {
            return "redirect:/usuarios?error=" + normalizarMensaje(ex.getMessage());
        }
    }

    @GetMapping("/{id}/carnet/pdf")
    public ResponseEntity<?> descargarCarnet(@PathVariable Integer id) {
        try {
            Usuario usuario = usuarioService.obtenerPorId(id);
            Path pdfPath = carnetGeneratorService.generarCarnetPdf(usuario);
            Resource resource = new FileSystemResource(pdfPath);
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_PDF)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + pdfPath.getFileName() + "\"")
                    .body(resource);
        } catch (RuntimeException ex) {
            return ResponseEntity.status(302)
                    .location(URI.create("/usuarios?error=" + normalizarMensaje(ex.getMessage())))
                    .build();
        }
    }

    private void cargarRoles(Model model) {
        model.addAttribute("rolesDisponibles", new String[]{"ADMINISTRADOR", "COORDINADOR", "GUARDA_SEGURIDAD"});
    }

    private void cargarFormulario(Model model, Usuario usuario, String modo, String rol, String tipoDocumento,
                                  String numeroDocumento, String nombres, String apellidos,
                                  String telefono, String estado, String usernameActual, String correoActual) {
        model.addAttribute("modoFormulario", modo);
        model.addAttribute("usuarioEdicion", usuario);
        model.addAttribute("rol", rol);
        model.addAttribute("tipoDocumento", tipoDocumento);
        model.addAttribute("numeroDocumento", numeroDocumento);
        model.addAttribute("nombres", nombres);
        model.addAttribute("apellidos", apellidos);
        model.addAttribute("telefono", telefono);
        model.addAttribute("estado", estado);
        model.addAttribute("usernameActual", usernameActual);
        model.addAttribute("correoActual", correoActual);
        model.addAttribute("fotoActual", usuario == null ? null : usuario.getFotoUrl());

        if (nombres != null && apellidos != null && !nombres.isBlank() && !apellidos.isBlank()) {
            model.addAttribute("usernamePreview", usuario == null
                    ? usuarioService.obtenerUsernameGeneradoPreview(nombres, apellidos)
                    : usernameActual);
        }
    }

    private void cargarBase(Model model, Authentication authentication) {
        Usuario usuario = usuarioService.obtenerPorUsername(authentication.getName());
        model.addAttribute("activeMenu", "usuarios");
        model.addAttribute("nombreUsuario", usuario.getNombres() + " " + usuario.getApellidos());
        model.addAttribute("rolUsuario", usuario.getRol().getNombre());
    }

    private String redirigirConError(String mensaje) {
        return "redirect:/usuarios?error=" + normalizarMensaje(mensaje);
    }

    private String normalizarMensaje(String mensaje) {
        return URLEncoder.encode(mensaje == null ? "" : mensaje, StandardCharsets.UTF_8);
    }
}
