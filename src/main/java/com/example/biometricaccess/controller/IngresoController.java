package com.example.biometricaccess.controller;

import com.example.biometricaccess.model.Usuario;
import com.example.biometricaccess.service.EquipoService;
import com.example.biometricaccess.service.IngresoService;
import com.example.biometricaccess.service.UsuarioService;
import com.example.biometricaccess.service.VehiculoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequiredArgsConstructor
@RequestMapping("/ingresos")
public class IngresoController {

    private final IngresoService ingresoService;
    private final UsuarioService usuarioService;
    private final EquipoService equipoService;
    private final VehiculoService vehiculoService;

    @GetMapping
    public String modulo(@RequestParam(required = false) String filtro,
                         @RequestParam(required = false) String ok,
                         @RequestParam(required = false) String error,
                         Model model,
                         Authentication authentication) {
        Usuario usuario = cargarBase(model, authentication);
        model.addAttribute("registros", ingresoService.buscar(filtro));
        model.addAttribute("filtro", filtro);
        model.addAttribute("ok", ok);
        model.addAttribute("error", error);
        model.addAttribute("usuarioRegistraNombre", usuario.getNombres() + " " + usuario.getApellidos());
        model.addAttribute("tiposIngresoDisponibles", new String[]{"PEATONAL", "CON_EQUIPO", "CON_VEHICULO"});
        model.addAttribute("tipoIngreso", "PEATONAL");
        return "ingresos";
    }

    @GetMapping("/qr")
    public String moduloQr(@RequestParam(required = false) String ok,
                           @RequestParam(required = false) String error,
                           Model model,
                           Authentication authentication) {
        Usuario usuario = cargarBase(model, authentication);
        model.addAttribute("activeMenu", "ingresos");
        model.addAttribute("ok", ok);
        model.addAttribute("error", error);
        model.addAttribute("usuarioRegistraNombre", usuario.getNombres() + " " + usuario.getApellidos());
        model.addAttribute("tiposIngresoDisponibles", new String[]{"PEATONAL", "CON_EQUIPO", "CON_VEHICULO"});
        return "ingresos_qr";
    }

    @PostMapping("/registrar")
    public String registrar(@RequestParam String identificadorVisitante,
                            @RequestParam String tipoIngreso,
                            @RequestParam(required = false) String referenciaActivo,
                            @RequestParam(required = false) String motivoVisita,
                            @RequestParam(required = false) String observaciones,
                            Authentication authentication) {
        Usuario usuario = usuarioService.obtenerPorUsername(authentication.getName());

        try {
            ingresoService.registrarIngreso(identificadorVisitante, tipoIngreso, referenciaActivo, motivoVisita, observaciones, usuario);
            return "redirect:/ingresos?ok=registrado";
        } catch (RuntimeException ex) {
            return "redirect:/ingresos?error=" + normalizarMensaje(ex.getMessage());
        }
    }

    @PostMapping("/qr/registrar")
    public String registrarPorQr(@RequestParam String qrToken,
                                 @RequestParam String tipoIngreso,
                                 @RequestParam(required = false) String referenciaActivo,
                                 @RequestParam(required = false) String motivoVisita,
                                 @RequestParam(required = false) String observaciones,
                                 Authentication authentication) {
        Usuario usuario = usuarioService.obtenerPorUsername(authentication.getName());

        try {
            ingresoService.registrarIngresoPorQr(qrToken, tipoIngreso, referenciaActivo, motivoVisita, observaciones, usuario);
            return "redirect:/ingresos/qr?ok=registrado";
        } catch (RuntimeException ex) {
            return "redirect:/ingresos/qr?error=" + normalizarMensaje(ex.getMessage());
        }
    }

    @PostMapping("/qr/registrar-json")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> registrarPorQrJson(@RequestParam String qrToken,
                                                                  @RequestParam String tipoIngreso,
                                                                  @RequestParam(required = false) String referenciaActivo,
                                                                  @RequestParam(required = false) String motivoVisita,
                                                                  @RequestParam(required = false) String observaciones,
                                                                  Authentication authentication) {
        Usuario usuario = usuarioService.obtenerPorUsername(authentication.getName());

        try {
            var ingreso = ingresoService.registrarIngresoPorQr(qrToken, tipoIngreso, referenciaActivo, motivoVisita, observaciones, usuario);
            return ResponseEntity.ok(Map.of(
                    "ok", true,
                    "tipoIngreso", ingreso.getTipoIngreso(),
                    "estadoIngreso", ingreso.getEstadoIngreso(),
                    "nombreVisitante", ingreso.getVisitante().getNombres() + " " + ingreso.getVisitante().getApellidos()
            ));
        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest().body(Map.of(
                    "ok", false,
                    "error", ex.getMessage()
            ));
        }
    }

    @PostMapping("/qr/equipo-y-registrar-json")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> registrarEquipoEIngreso(@RequestParam String identificadorVisitante,
                                                                       @RequestParam String qrToken,
                                                                       @RequestParam String tipoEquipo,
                                                                       @RequestParam(required = false) String marca,
                                                                       @RequestParam(required = false) String modelo,
                                                                       @RequestParam String serial,
                                                                       @RequestParam(required = false) String color,
                                                                       @RequestParam(required = false) String observacionesEquipo,
                                                                       @RequestParam(required = false) String motivoVisita,
                                                                       @RequestParam(required = false) String observacionesIngreso,
                                                                       Authentication authentication) {
        Usuario usuario = usuarioService.obtenerPorUsername(authentication.getName());

        try {
            var equipo = equipoService.crearEquipo(identificadorVisitante, tipoEquipo, marca, modelo, serial, color, observacionesEquipo);
            var ingreso = ingresoService.registrarIngresoPorQr(qrToken, "CON_EQUIPO", equipo.getSerial(), motivoVisita, observacionesIngreso, usuario);
            return ResponseEntity.ok(Map.of(
                    "ok", true,
                    "tipoIngreso", ingreso.getTipoIngreso(),
                    "estadoIngreso", ingreso.getEstadoIngreso(),
                    "nombreVisitante", ingreso.getVisitante().getNombres() + " " + ingreso.getVisitante().getApellidos()
            ));
        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest().body(Map.of(
                    "ok", false,
                    "error", ex.getMessage()
            ));
        }
    }

    @PostMapping("/qr/vehiculo-y-registrar-json")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> registrarVehiculoEIngreso(@RequestParam String identificadorVisitante,
                                                                         @RequestParam String qrToken,
                                                                         @RequestParam String tipoVehiculo,
                                                                         @RequestParam String placa,
                                                                         @RequestParam(required = false) String marca,
                                                                         @RequestParam(required = false) String modelo,
                                                                         @RequestParam(required = false) String color,
                                                                         @RequestParam(required = false) String observacionesVehiculo,
                                                                         @RequestParam(required = false) String motivoVisita,
                                                                         @RequestParam(required = false) String observacionesIngreso,
                                                                         Authentication authentication) {
        Usuario usuario = usuarioService.obtenerPorUsername(authentication.getName());

        try {
            var vehiculo = vehiculoService.crearVehiculo(identificadorVisitante, tipoVehiculo, placa, marca, modelo, color, observacionesVehiculo);
            var ingreso = ingresoService.registrarIngresoPorQr(qrToken, "CON_VEHICULO", vehiculo.getPlaca(), motivoVisita, observacionesIngreso, usuario);
            return ResponseEntity.ok(Map.of(
                    "ok", true,
                    "tipoIngreso", ingreso.getTipoIngreso(),
                    "estadoIngreso", ingreso.getEstadoIngreso(),
                    "nombreVisitante", ingreso.getVisitante().getNombres() + " " + ingreso.getVisitante().getApellidos()
            ));
        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest().body(Map.of(
                    "ok", false,
                    "error", ex.getMessage()
            ));
        }
    }

    @PostMapping("/{id}/cerrar")
    public String cerrarSalida(@PathVariable Long id, Authentication authentication) {
        try {
            ingresoService.cerrarSalida(id);
            Usuario usuario = usuarioService.obtenerPorUsername(authentication.getName());
            return "redirect:/ingresos?ok=salida";
        } catch (RuntimeException ex) {
            return "redirect:/ingresos?error=" + normalizarMensaje(ex.getMessage());
        }
    }

    @GetMapping("/referencias")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> referencias(@RequestParam String identificadorVisitante,
                                                           @RequestParam String tipoIngreso) {
        try {
            Map<String, Object> contexto = new LinkedHashMap<>(ingresoService.obtenerContextoVisitante(identificadorVisitante, tipoIngreso));
            contexto.put("error", "");
            return ResponseEntity.ok(contexto);
        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest().body(Map.of(
                    "items", List.of(),
                    "codigoVisitante", "",
                    "nombreVisitante", "",
                    "perfilVisitante", "",
                    "error", ex.getMessage()
            ));
        }
    }

    @GetMapping("/qr/contexto")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> contextoQr(@RequestParam String qrToken,
                                                           @RequestParam String tipoIngreso) {
        try {
            Map<String, Object> contexto = new LinkedHashMap<>(ingresoService.obtenerContextoVisitantePorQr(qrToken, tipoIngreso));
            contexto.put("error", "");
            return ResponseEntity.ok(contexto);
        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest().body(Map.of(
                    "items", List.of(),
                    "qrToken", "",
                    "codigoVisitante", "",
                    "nombreVisitante", "",
                    "perfilVisitante", "",
                    "error", ex.getMessage()
            ));
        }
    }

    private Usuario cargarBase(Model model, Authentication authentication) {
        Usuario usuario = usuarioService.obtenerPorUsername(authentication.getName());
        model.addAttribute("activeMenu", "ingresos");
        model.addAttribute("nombreUsuario", usuario.getNombres() + " " + usuario.getApellidos());
        model.addAttribute("rolUsuario", usuario.getRol().getNombre());
        return usuario;
    }

    private String normalizarMensaje(String mensaje) {
        return mensaje == null ? "" : mensaje.replace(" ", "%20");
    }
}
