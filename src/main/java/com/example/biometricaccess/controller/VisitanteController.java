package com.example.biometricaccess.controller;

import com.example.biometricaccess.model.Usuario;
import com.example.biometricaccess.model.Visitante;
import com.example.biometricaccess.service.CorreoMasivoService;
import com.example.biometricaccess.service.UsuarioService;
import com.example.biometricaccess.service.VisitanteService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/personal")
public class VisitanteController {

    private final VisitanteService visitanteService;
    private final UsuarioService usuarioService;
    private final CorreoMasivoService correoMasivoService;

    @GetMapping
    public String modulo(@RequestParam(required = false) String filtro,
                         @RequestParam(required = false) String modo,
                         @RequestParam(required = false) Integer id,
                         @RequestParam(required = false) String ok,
                         @RequestParam(required = false) String error,
                         Model model,
                         Authentication authentication) {
        Usuario usuario = cargarBase(model, authentication);
        model.addAttribute("registros", visitanteService.buscar(filtro));
        model.addAttribute("filtro", filtro);
        model.addAttribute("ok", ok);
        model.addAttribute("error", error);
        model.addAttribute("puedeInhabilitar", puedeInhabilitar(usuario));
        model.addAttribute("puedeCambiarEstado", puedeInhabilitar(usuario));
        cargarPerfiles(model);

        if ("editar".equalsIgnoreCase(modo) && id != null) {
            Visitante visitante = visitanteService.obtenerPorId(id);
            cargarFormulario(model, visitante, "edicion");
        } else {
            cargarFormulario(model, null, "registro");
        }

        return "personal";
    }

    @PostMapping("/registrar")
    public String registrar(@RequestParam String tipoDocumento,
                            @RequestParam String numeroDocumento,
                            @RequestParam String nombres,
                            @RequestParam String apellidos,
                            @RequestParam String perfil,
                            @RequestParam(required = false) String empresaDependencia,
                            @RequestParam(required = false) String telefono,
                            @RequestParam(required = false) String email,
                            Authentication authentication) {
        try {
            Visitante visitante = visitanteService.crearVisitante(tipoDocumento, numeroDocumento, nombres, apellidos, perfil, empresaDependencia, telefono, email);
            if (visitante.getEmail() != null && !visitante.getEmail().isBlank()) {
                try {
                    correoMasivoService.enviarQrAccesoPersonal(
                            visitante.getEmail(),
                            visitante.getNombres() + " " + visitante.getApellidos(),
                            visitante.getPerfil(),
                            visitante.getQrToken()
                    );
                    return "redirect:/personal?ok=registrado";
                } catch (Throwable ex) {
                    return "redirect:/personal?ok=registrado&error=" + normalizarMensaje(ex.getMessage());
                }
            }
            return "redirect:/personal?ok=registrado&error=No%20se%20registro%20correo%20electronico%20para%20enviar%20el%20QR.";
        } catch (RuntimeException ex) {
            return "redirect:/personal?error=" + normalizarMensaje(ex.getMessage());
        }
    }

    @PostMapping("/{id}/editar")
    public String editar(@PathVariable Integer id,
                         @RequestParam String tipoDocumento,
                         @RequestParam String numeroDocumento,
                         @RequestParam String nombres,
                         @RequestParam String apellidos,
                         @RequestParam String perfil,
                         @RequestParam(required = false) String empresaDependencia,
                         @RequestParam(required = false) String telefono,
                         @RequestParam(required = false) String email,
                         @RequestParam String estado,
                         Authentication authentication) {
        Usuario usuario = usuarioService.obtenerPorUsername(authentication.getName());

        if (!puedeInhabilitar(usuario)) {
            Visitante visitanteActual = visitanteService.obtenerPorId(id);
            if (!visitanteActual.getEstado().equalsIgnoreCase(estado)) {
                return "redirect:/personal?modo=editar&id=" + id + "&error=No%20tienes%20permiso%20para%20cambiar%20el%20estado%20del%20personal.";
            }
        }

        try {
            visitanteService.actualizarVisitante(id, tipoDocumento, numeroDocumento, nombres, apellidos, perfil, empresaDependencia, telefono, email, estado);
            return "redirect:/personal?ok=actualizado";
        } catch (RuntimeException ex) {
            return "redirect:/personal?modo=editar&id=" + id + "&error=" + normalizarMensaje(ex.getMessage());
        }
    }

    @PostMapping("/{id}/inactivar")
    public String inactivar(@PathVariable Integer id, Authentication authentication) {
        Usuario usuario = usuarioService.obtenerPorUsername(authentication.getName());
        if (!puedeInhabilitar(usuario)) {
            return "redirect:/personal?error=No%20tienes%20permiso%20para%20inhabilitar%20personal.";
        }

        try {
            visitanteService.inhabilitarVisitante(id);
            return "redirect:/personal?ok=inactivado";
        } catch (RuntimeException ex) {
            return "redirect:/personal?error=" + normalizarMensaje(ex.getMessage());
        }
    }

    private Usuario cargarBase(Model model, Authentication authentication) {
        Usuario usuario = usuarioService.obtenerPorUsername(authentication.getName());
        model.addAttribute("activeMenu", "personal");
        model.addAttribute("nombreUsuario", usuario.getNombres() + " " + usuario.getApellidos());
        model.addAttribute("rolUsuario", usuario.getRol().getNombre());
        return usuario;
    }

    private void cargarPerfiles(Model model) {
        model.addAttribute("perfilesDisponibles", new String[]{"APRENDIZ", "INSTRUCTOR", "VISITANTE", "FUNCIONARIO"});
    }

    private void cargarFormulario(Model model, Visitante visitante, String modo) {
        model.addAttribute("modoFormulario", modo);
        model.addAttribute("visitanteEdicion", visitante);
        model.addAttribute("tipoDocumento", visitante == null ? "CC" : visitante.getTipoDocumento());
        model.addAttribute("numeroDocumento", visitante == null ? null : visitante.getNumeroDocumento());
        model.addAttribute("nombres", visitante == null ? null : visitante.getNombres());
        model.addAttribute("apellidos", visitante == null ? null : visitante.getApellidos());
        model.addAttribute("perfil", visitante == null ? "VISITANTE" : visitante.getPerfil());
        model.addAttribute("empresaDependencia", visitante == null ? null : visitante.getEmpresaDependencia());
        model.addAttribute("telefono", visitante == null ? null : visitante.getTelefono());
        model.addAttribute("email", visitante == null ? null : visitante.getEmail());
        model.addAttribute("estado", visitante == null ? "ACTIVO" : visitante.getEstado());
        model.addAttribute("codigoVisitante", visitante == null ? "Se generara al guardar" : visitante.getCodigoVisitante());
    }

    private boolean puedeInhabilitar(Usuario usuario) {
        String rol = usuario.getRol().getNombre();
        return "ADMINISTRADOR".equalsIgnoreCase(rol) || "COORDINADOR".equalsIgnoreCase(rol);
    }

    private String normalizarMensaje(String mensaje) {
        return mensaje == null ? "" : mensaje.replace(" ", "%20");
    }
}



