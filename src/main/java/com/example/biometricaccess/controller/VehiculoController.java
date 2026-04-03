package com.example.biometricaccess.controller;

import com.example.biometricaccess.model.Usuario;
import com.example.biometricaccess.model.Vehiculo;
import com.example.biometricaccess.service.UsuarioService;
import com.example.biometricaccess.service.VehiculoService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/vehiculos")
public class VehiculoController {

    private final VehiculoService vehiculoService;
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
        model.addAttribute("registros", vehiculoService.buscar(filtro));
        model.addAttribute("filtro", filtro);
        model.addAttribute("ok", ok);
        model.addAttribute("error", error);
        model.addAttribute("puedeInhabilitar", puedeInhabilitar(usuario));
        cargarTiposVehiculo(model);

        if ("editar".equalsIgnoreCase(modo) && id != null) {
            Vehiculo vehiculo = vehiculoService.obtenerPorId(id);
            cargarFormulario(model, vehiculo, "edicion");
        } else {
            cargarFormulario(model, null, "registro");
            if (identificadorVisitante != null && !identificadorVisitante.isBlank()) {
                try {
                    var visitante = vehiculoService.obtenerVisitantePorIdentificador(identificadorVisitante);
                    model.addAttribute("identificadorVisitante", identificadorVisitante.trim());
                    model.addAttribute("visitanteNombre", visitante.getNombres() + " " + visitante.getApellidos());
                } catch (RuntimeException ex) {
                    model.addAttribute("error", ex.getMessage());
                }
            }
        }

        return "vehiculos";
    }

    @PostMapping("/registrar")
    public String registrar(@RequestParam String identificadorVisitante,
                            @RequestParam String tipoVehiculo,
                            @RequestParam String placa,
                            @RequestParam(required = false) String marca,
                            @RequestParam(required = false) String modelo,
                            @RequestParam(required = false) String color,
                            @RequestParam(required = false) String observaciones,
                            Authentication authentication) {
        try {
            Vehiculo vehiculo = vehiculoService.crearVehiculo(identificadorVisitante, tipoVehiculo, placa, marca, modelo, color, observaciones);
            Usuario actor = usuarioService.obtenerPorUsername(authentication.getName());
            return "redirect:/vehiculos?ok=registrado";
        } catch (RuntimeException ex) {
            return "redirect:/vehiculos?error=" + normalizarMensaje(ex.getMessage());
        }
    }

    @PostMapping("/{id}/editar")
    public String editar(@PathVariable Integer id,
                         @RequestParam String identificadorVisitante,
                         @RequestParam String tipoVehiculo,
                         @RequestParam String placa,
                         @RequestParam(required = false) String marca,
                         @RequestParam(required = false) String modelo,
                         @RequestParam(required = false) String color,
                         @RequestParam(required = false) String observaciones,
                         @RequestParam String estado,
                         Authentication authentication) {
        Usuario usuario = usuarioService.obtenerPorUsername(authentication.getName());
        if (!puedeInhabilitar(usuario)) {
            Vehiculo vehiculoActual = vehiculoService.obtenerPorId(id);
            if (!vehiculoActual.getEstado().equalsIgnoreCase(estado)) {
                return "redirect:/vehiculos?modo=editar&id=" + id + "&error=No%20tienes%20permiso%20para%20cambiar%20el%20estado%20del%20vehiculo.";
            }
        }

        try {
            vehiculoService.actualizarVehiculo(id, identificadorVisitante, tipoVehiculo, placa, marca, modelo, color, observaciones, estado);
            return "redirect:/vehiculos?ok=actualizado";
        } catch (RuntimeException ex) {
            return "redirect:/vehiculos?modo=editar&id=" + id + "&error=" + normalizarMensaje(ex.getMessage());
        }
    }

    @PostMapping("/{id}/inactivar")
    public String inactivar(@PathVariable Integer id, Authentication authentication) {
        Usuario usuario = usuarioService.obtenerPorUsername(authentication.getName());
        if (!puedeInhabilitar(usuario)) {
            return "redirect:/vehiculos?error=No%20tienes%20permiso%20para%20inhabilitar%20vehiculos.";
        }

        try {
            vehiculoService.inhabilitarVehiculo(id);
            return "redirect:/vehiculos?ok=inactivado";
        } catch (RuntimeException ex) {
            return "redirect:/vehiculos?error=" + normalizarMensaje(ex.getMessage());
        }
    }

    private Usuario cargarBase(Model model, Authentication authentication) {
        Usuario usuario = usuarioService.obtenerPorUsername(authentication.getName());
        model.addAttribute("activeMenu", "vehiculos");
        model.addAttribute("nombreUsuario", usuario.getNombres() + " " + usuario.getApellidos());
        model.addAttribute("rolUsuario", usuario.getRol().getNombre());
        return usuario;
    }

    private void cargarTiposVehiculo(Model model) {
        model.addAttribute("tiposVehiculoDisponibles", new String[]{"CARRO", "MOTO", "BICICLETA", "OTRO"});
    }

    private void cargarFormulario(Model model, Vehiculo vehiculo, String modo) {
        model.addAttribute("modoFormulario", modo);
        model.addAttribute("vehiculoEdicion", vehiculo);
        model.addAttribute("identificadorVisitante", vehiculo == null ? null : vehiculo.getVisitante().getCodigoVisitante());
        model.addAttribute("visitanteNombre", vehiculo == null ? null : vehiculo.getVisitante().getNombres() + " " + vehiculo.getVisitante().getApellidos());
        model.addAttribute("tipoVehiculo", vehiculo == null ? "CARRO" : vehiculo.getTipoVehiculo());
        model.addAttribute("placa", vehiculo == null ? null : vehiculo.getPlaca());
        model.addAttribute("marca", vehiculo == null ? null : vehiculo.getMarca());
        model.addAttribute("modelo", vehiculo == null ? null : vehiculo.getModelo());
        model.addAttribute("color", vehiculo == null ? null : vehiculo.getColor());
        model.addAttribute("observaciones", vehiculo == null ? null : vehiculo.getObservaciones());
        model.addAttribute("estado", vehiculo == null ? "ACTIVO" : vehiculo.getEstado());
    }

    private boolean puedeInhabilitar(Usuario usuario) {
        String rol = usuario.getRol().getNombre();
        return "ADMINISTRADOR".equalsIgnoreCase(rol) || "COORDINADOR".equalsIgnoreCase(rol);
    }

    private String normalizarMensaje(String mensaje) {
        return mensaje == null ? "" : mensaje.replace(" ", "%20");
    }
}


