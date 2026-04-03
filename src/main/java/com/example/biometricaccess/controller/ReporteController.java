package com.example.biometricaccess.controller;

import com.example.biometricaccess.model.Usuario;
import com.example.biometricaccess.service.ReporteService;
import com.example.biometricaccess.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

@Controller
@RequiredArgsConstructor
@RequestMapping("/reportes")
public class ReporteController {

    private final ReporteService reporteService;
    private final UsuarioService usuarioService;

    @GetMapping
    public String modulo(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaDesde,
                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaHasta,
                         @RequestParam(required = false) String tipoIngreso,
                         @RequestParam(required = false) String estadoIngreso,
                         @RequestParam(required = false) String identificadorVisitante,
                         @RequestParam(required = false) String perfilVisitante,
                         @RequestParam(required = false) String estadoVisitante,
                         @RequestParam(required = false) String tipoEquipo,
                         @RequestParam(required = false) String estadoEquipo,
                         @RequestParam(required = false) String visitanteEquipo,
                         @RequestParam(required = false) String tipoVehiculo,
                         @RequestParam(required = false) String estadoVehiculo,
                         @RequestParam(required = false) String visitanteVehiculo,
                         Model model,
                         Authentication authentication) {
        Usuario usuario = usuarioService.obtenerPorUsername(authentication.getName());
        model.addAttribute("activeMenu", "reportes");
        model.addAttribute("nombreUsuario", usuario.getNombres() + " " + usuario.getApellidos());
        model.addAttribute("rolUsuario", usuario.getRol().getNombre());
        model.addAttribute("fechaDesde", fechaDesde);
        model.addAttribute("fechaHasta", fechaHasta);
        model.addAttribute("tipoIngreso", tipoIngreso);
        model.addAttribute("estadoIngreso", estadoIngreso);
        model.addAttribute("identificadorVisitante", identificadorVisitante);
        model.addAttribute("perfilVisitante", perfilVisitante);
        model.addAttribute("estadoVisitante", estadoVisitante);
        model.addAttribute("tipoEquipo", tipoEquipo);
        model.addAttribute("estadoEquipo", estadoEquipo);
        model.addAttribute("visitanteEquipo", visitanteEquipo);
        model.addAttribute("tipoVehiculo", tipoVehiculo);
        model.addAttribute("estadoVehiculo", estadoVehiculo);
        model.addAttribute("visitanteVehiculo", visitanteVehiculo);
        model.addAttribute("tiposIngresoDisponibles", new String[]{"PEATONAL", "CON_EQUIPO", "CON_VEHICULO"});
        model.addAttribute("estadosIngresoDisponibles", new String[]{"ACTIVO", "FINALIZADO"});
        model.addAttribute("perfilesVisitanteDisponibles", new String[]{"APRENDIZ", "INSTRUCTOR", "VISITANTE", "FUNCIONARIO"});
        model.addAttribute("estadosBasicosDisponibles", new String[]{"ACTIVO", "INACTIVO"});
        model.addAttribute("tiposEquipoDisponibles", new String[]{"PORTATIL", "CELULAR", "TABLET", "OTRO"});
        model.addAttribute("tiposVehiculoDisponibles", new String[]{"CARRO", "MOTO", "BICICLETA", "OTRO"});
        return "reportes";
    }

    @GetMapping(value = "/ingresos.pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> descargarReporteIngresos(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaDesde,
                                                           @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaHasta,
                                                           @RequestParam(required = false) String tipoIngreso,
                                                           @RequestParam(required = false) String estadoIngreso,
                                                           @RequestParam(required = false) String identificadorVisitante,
                                                           Authentication authentication) {
        byte[] pdf = reporteService.generarReporteIngresos(fechaDesde, fechaHasta, tipoIngreso, estadoIngreso, identificadorVisitante);
        registrarDescarga(authentication, "REPORTE_INGRESOS", "Descarga de reporte PDF de ingresos");
        return construirRespuestaPdf(pdf, "reporte_ingresos.pdf");
    }

    @GetMapping(value = "/estadistico-general.pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> descargarReporteEstadisticoGeneral(Authentication authentication) {
        byte[] pdf = reporteService.generarReporteEstadisticoGeneral();
        registrarDescarga(authentication, "REPORTE_ESTADISTICO", "Descarga de reporte PDF estadistico general");
        return construirRespuestaPdf(pdf, "reporte_estadistico_general.pdf");
    }

    @GetMapping(value = "/personal.pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> descargarReportePersonal(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaDesde,
                                                             @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaHasta,
                                                             @RequestParam(required = false) String perfilVisitante,
                                                             @RequestParam(required = false) String estadoVisitante,
                                                             Authentication authentication) {
        byte[] pdf = reporteService.generarReportePersonal(fechaDesde, fechaHasta, perfilVisitante, estadoVisitante);
        registrarDescarga(authentication, "REPORTE_PERSONAL", "Descarga de reporte PDF de personal");
        return construirRespuestaPdf(pdf, "reporte_personal.pdf");
    }

    @GetMapping(value = "/equipos.pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> descargarReporteEquipos(@RequestParam(required = false) String tipoEquipo,
                                                          @RequestParam(required = false) String estadoEquipo,
                                                          @RequestParam(required = false) String visitanteEquipo,
                                                          Authentication authentication) {
        byte[] pdf = reporteService.generarReporteEquipos(tipoEquipo, estadoEquipo, visitanteEquipo);
        registrarDescarga(authentication, "REPORTE_EQUIPOS", "Descarga de reporte PDF de equipos");
        return construirRespuestaPdf(pdf, "reporte_equipos.pdf");
    }

    @GetMapping(value = "/vehiculos.pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> descargarReporteVehiculos(@RequestParam(required = false) String tipoVehiculo,
                                                            @RequestParam(required = false) String estadoVehiculo,
                                                            @RequestParam(required = false) String visitanteVehiculo,
                                                            Authentication authentication) {
        byte[] pdf = reporteService.generarReporteVehiculos(tipoVehiculo, estadoVehiculo, visitanteVehiculo);
        registrarDescarga(authentication, "REPORTE_VEHICULOS", "Descarga de reporte PDF de vehiculos");
        return construirRespuestaPdf(pdf, "reporte_vehiculos.pdf");
    }

    private void registrarDescarga(Authentication authentication, String accion, String detalle) {
        try {
            Usuario usuario = usuarioService.obtenerPorUsername(authentication.getName());
        } catch (Exception ignored) {
        }
    }

    private ResponseEntity<byte[]> construirRespuestaPdf(byte[] pdf, String nombreArchivo) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.inline().filename(nombreArchivo).build());
        return ResponseEntity.ok()
                .headers(headers)
                .body(pdf);
    }
}




