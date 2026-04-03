package com.example.biometricaccess.controller;

import com.example.biometricaccess.model.Equipo;
import com.example.biometricaccess.model.Usuario;
import com.example.biometricaccess.service.EquipoService;
import com.example.biometricaccess.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/equipos")
public class EquipoController {

    private final EquipoService equipoService;
    private final UsuarioService usuarioService;

    @GetMapping
    public String modulo(@RequestParam(required = false) String filtro,
                         @RequestParam(required = false) String identificadorVisitante,
                         @RequestParam(required = false) String modo,
                         @RequestParam(required = false) Integer id,
                         @RequestParam(required = false) String ok,
                         @RequestParam(required = false) String error,
                         Model model,
                         Authentication authentication) {
        Usuario usuario = cargarBase(model, authentication);
        model.addAttribute("registros", equipoService.buscar(filtro));
        model.addAttribute("filtro", filtro);
        model.addAttribute("ok", ok);
        model.addAttribute("error", error);
        model.addAttribute("puedeInhabilitar", puedeInhabilitar(usuario));
        cargarTiposEquipo(model);

        if ("editar".equalsIgnoreCase(modo) && id != null) {
            Equipo equipo = equipoService.obtenerPorId(id);
            cargarFormulario(model, equipo, "edicion");
        } else {
            cargarFormulario(model, null, "registro");
            if (identificadorVisitante != null && !identificadorVisitante.isBlank()) {
                try {
                    var visitante = equipoService.obtenerVisitantePorIdentificador(identificadorVisitante);
                    model.addAttribute("identificadorVisitante", identificadorVisitante.trim());
                    model.addAttribute("visitanteNombre", visitante.getNombres() + " " + visitante.getApellidos());
                } catch (RuntimeException ex) {
                    model.addAttribute("error", ex.getMessage());
                }
            }
        }

        return "equipos";
    }

    @PostMapping("/registrar")
    public String registrar(@RequestParam String identificadorVisitante,
                            @RequestParam String tipoEquipo,
                            @RequestParam(required = false) String marca,
                            @RequestParam(required = false) String modelo,
                            @RequestParam String serial,
                            @RequestParam(required = false) String color,
                            @RequestParam(required = false) String observaciones,
                            Authentication authentication) {
        try {
            Equipo equipo = equipoService.crearEquipo(identificadorVisitante, tipoEquipo, marca, modelo, serial, color, observaciones);
            Usuario actor = usuarioService.obtenerPorUsername(authentication.getName());
            return "redirect:/equipos?ok=registrado";
        } catch (RuntimeException ex) {
            return "redirect:/equipos?error=" + normalizarMensaje(ex.getMessage());
        }
    }

    @PostMapping("/{id}/editar")
    public String editar(@PathVariable Integer id,
                         @RequestParam String identificadorVisitante,
                         @RequestParam String tipoEquipo,
                         @RequestParam(required = false) String marca,
                         @RequestParam(required = false) String modelo,
                         @RequestParam String serial,
                         @RequestParam(required = false) String color,
                         @RequestParam(required = false) String observaciones,
                         @RequestParam String estado,
                         Authentication authentication) {
        Usuario usuario = usuarioService.obtenerPorUsername(authentication.getName());
        if (!puedeInhabilitar(usuario)) {
            Equipo equipoActual = equipoService.obtenerPorId(id);
            if (!equipoActual.getEstado().equalsIgnoreCase(estado)) {
                return "redirect:/equipos?modo=editar&id=" + id + "&error=No%20tienes%20permiso%20para%20cambiar%20el%20estado%20del%20equipo.";
            }
        }

        try {
            equipoService.actualizarEquipo(id, identificadorVisitante, tipoEquipo, marca, modelo, serial, color, observaciones, estado);
            return "redirect:/equipos?ok=actualizado";
        } catch (RuntimeException ex) {
            return "redirect:/equipos?modo=editar&id=" + id + "&error=" + normalizarMensaje(ex.getMessage());
        }
    }

    @PostMapping("/{id}/inactivar")
    public String inactivar(@PathVariable Integer id, Authentication authentication) {
        Usuario usuario = usuarioService.obtenerPorUsername(authentication.getName());
        if (!puedeInhabilitar(usuario)) {
            return "redirect:/equipos?error=No%20tienes%20permiso%20para%20inhabilitar%20equipos.";
        }

        try {
            equipoService.inhabilitarEquipo(id);
            return "redirect:/equipos?ok=inactivado";
        } catch (RuntimeException ex) {
            return "redirect:/equipos?error=" + normalizarMensaje(ex.getMessage());
        }
    }

    private Usuario cargarBase(Model model, Authentication authentication) {
        Usuario usuario = usuarioService.obtenerPorUsername(authentication.getName());
        model.addAttribute("activeMenu", "equipos");
        model.addAttribute("nombreUsuario", usuario.getNombres() + " " + usuario.getApellidos());
        model.addAttribute("rolUsuario", usuario.getRol().getNombre());
        return usuario;
    }

    private void cargarTiposEquipo(Model model) {
        model.addAttribute("tiposEquipoDisponibles", new String[]{"PORTATIL", "CELULAR", "TABLET", "OTRO"});
    }

    private void cargarFormulario(Model model, Equipo equipo, String modo) {
        model.addAttribute("modoFormulario", modo);
        model.addAttribute("equipoEdicion", equipo);
        model.addAttribute("identificadorVisitante", equipo == null ? null : equipo.getVisitante().getCodigoVisitante());
        model.addAttribute("visitanteNombre", equipo == null ? null : equipo.getVisitante().getNombres() + " " + equipo.getVisitante().getApellidos());
        model.addAttribute("tipoEquipo", equipo == null ? "PORTATIL" : equipo.getTipoEquipo());
        model.addAttribute("marca", equipo == null ? null : equipo.getMarca());
        model.addAttribute("modelo", equipo == null ? null : equipo.getModelo());
        model.addAttribute("serial", equipo == null ? null : equipo.getSerial());
        model.addAttribute("color", equipo == null ? null : equipo.getColor());
        model.addAttribute("observaciones", equipo == null ? null : equipo.getObservaciones());
        model.addAttribute("estado", equipo == null ? "ACTIVO" : equipo.getEstado());
    }

    private boolean puedeInhabilitar(Usuario usuario) {
        String rol = usuario.getRol().getNombre();
        return "ADMINISTRADOR".equalsIgnoreCase(rol) || "COORDINADOR".equalsIgnoreCase(rol);
    }

    private String normalizarMensaje(String mensaje) {
        return mensaje == null ? "" : mensaje.replace(" ", "%20");
    }
}


