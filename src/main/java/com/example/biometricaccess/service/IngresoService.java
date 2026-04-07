package com.example.biometricaccess.service;

import com.example.biometricaccess.model.Equipo;
import com.example.biometricaccess.model.Ingreso;
import com.example.biometricaccess.model.Usuario;
import com.example.biometricaccess.model.Vehiculo;
import com.example.biometricaccess.model.Visitante;
import com.example.biometricaccess.repository.EquipoRepository;
import com.example.biometricaccess.repository.IngresoRepository;
import com.example.biometricaccess.repository.VehiculoRepository;
import com.example.biometricaccess.repository.VisitanteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class IngresoService {

    private final IngresoRepository ingresoRepository;
    private final VisitanteRepository visitanteRepository;
    private final EquipoRepository equipoRepository;
    private final VehiculoRepository vehiculoRepository;

    public List<Ingreso> listar() {
        return ingresoRepository.findAll().stream()
                .sorted(Comparator
                        .comparing((Ingreso i) -> "FINALIZADO".equalsIgnoreCase(i.getEstadoIngreso()) ? 1 : 0)
                        .thenComparing(Ingreso::getFechaHoraIngreso, Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    public List<Ingreso> buscar(String filtro) {
        if (filtro == null || filtro.isBlank()) {
            return listar();
        }
        return ingresoRepository.buscarPorFiltro(filtro.trim());
    }

    public List<Map<String, String>> obtenerReferenciasDisponibles(String identificadorVisitante, String tipoIngreso) {
        Visitante visitante = buscarVisitante(identificadorVisitante);
        return obtenerReferenciasDisponibles(visitante, tipoIngreso);
    }

    public Map<String, Object> obtenerContextoVisitante(String identificadorVisitante, String tipoIngreso) {
        Visitante visitante = buscarVisitante(identificadorVisitante);
        return construirContextoVisitante(visitante, tipoIngreso);
    }

    public Map<String, Object> obtenerContextoVisitantePorQr(String qrToken, String tipoIngreso) {
        Visitante visitante = buscarVisitantePorQr(qrToken);
        return construirContextoVisitante(visitante, tipoIngreso);
    }

    public Ingreso registrarIngreso(String identificadorVisitante,
                                    String tipoIngreso,
                                    String referenciaActivo,
                                    String motivoVisita,
                                    String observaciones,
                                    Usuario usuarioRegistra) {
        Visitante visitante = buscarVisitante(identificadorVisitante);
        return registrarIngresoParaVisitante(visitante, tipoIngreso, referenciaActivo, motivoVisita, observaciones, usuarioRegistra);
    }

    public Ingreso registrarIngresoPorQr(String qrToken,
                                         String tipoIngreso,
                                         String referenciaActivo,
                                         String motivoVisita,
                                         String observaciones,
                                         Usuario usuarioRegistra) {
        Visitante visitante = buscarVisitantePorQr(qrToken);
        return registrarIngresoParaVisitante(visitante, tipoIngreso, referenciaActivo, motivoVisita, observaciones, usuarioRegistra);
    }

    public void cerrarSalida(Long idIngreso) {
        Ingreso ingreso = obtenerPorId(idIngreso);
        if ("FINALIZADO".equalsIgnoreCase(ingreso.getEstadoIngreso())) {
            throw new RuntimeException("El ingreso seleccionado ya fue finalizado.");
        }

        if ("PEATONAL".equalsIgnoreCase(ingreso.getTipoIngreso())) {
            throw new RuntimeException("Los ingresos peatonales no requieren cierre de salida.");
        }

        ingreso.setFechaHoraSalida(LocalDateTime.now());
        ingreso.setEstadoIngreso("FINALIZADO");
        ingresoRepository.save(ingreso);
    }

    public Ingreso obtenerPorId(Long idIngreso) {
        return ingresoRepository.findById(idIngreso)
                .orElseThrow(() -> new RuntimeException("Ingreso no encontrado."));
    }

    private Ingreso registrarIngresoParaVisitante(Visitante visitante,
                                                  String tipoIngreso,
                                                  String referenciaActivo,
                                                  String motivoVisita,
                                                  String observaciones,
                                                  Usuario usuarioRegistra) {
        validarVisitanteActivo(visitante);
        validarIngresoActivo(visitante.getId());

        String tipoNormalizado = normalizarTipoIngreso(tipoIngreso);
        Equipo equipo = null;
        Vehiculo vehiculo = null;

        if ("CON_EQUIPO".equals(tipoNormalizado)) {
            equipo = buscarEquipoActivoDelVisitante(visitante, referenciaActivo);
        }

        if ("CON_VEHICULO".equals(tipoNormalizado)) {
            vehiculo = buscarVehiculoActivoDelVisitante(visitante, referenciaActivo);
        }

        LocalDateTime fechaHoraIngreso = LocalDateTime.now();
        boolean requiereSalida = !"PEATONAL".equals(tipoNormalizado);

        Ingreso ingreso = Ingreso.builder()
                .visitante(visitante)
                .usuarioRegistra(usuarioRegistra)
                .tipoIngreso(tipoNormalizado)
                .fechaHoraIngreso(fechaHoraIngreso)
                .fechaHoraSalida(requiereSalida ? null : fechaHoraIngreso)
                .estadoIngreso(requiereSalida ? "ACTIVO" : "FINALIZADO")
                .equipo(equipo)
                .vehiculo(vehiculo)
                .motivoVisita(normalizarMotivoVisita(motivoVisita))
                .observaciones(normalizarTextoOpcional(observaciones))
                .build();

        return ingresoRepository.save(ingreso);
    }

    private Map<String, Object> construirContextoVisitante(Visitante visitante, String tipoIngreso) {
        return Map.of(
                "qrToken", visitante.getQrToken() == null ? "" : visitante.getQrToken(),
                "idVisitante", visitante.getId(),
                "codigoVisitante", visitante.getCodigoVisitante(),
                "nombreVisitante", visitante.getNombres() + " " + visitante.getApellidos(),
                "perfilVisitante", visitante.getPerfil(),
                "items", obtenerReferenciasDisponibles(visitante, tipoIngreso)
        );
    }

    private List<Map<String, String>> obtenerReferenciasDisponibles(Visitante visitante, String tipoIngreso) {
        String tipoNormalizado = normalizarTipoIngreso(tipoIngreso);

        if ("CON_EQUIPO".equals(tipoNormalizado)) {
            return equipoRepository.findByVisitante_IdAndEstadoOrderByFechaRegistroDesc(visitante.getId(), "ACTIVO").stream()
                    .map(equipo -> Map.of(
                            "valor", equipo.getSerial(),
                            "texto", equipo.getSerial() + " - " + construirDescripcionEquipo(equipo)
                    ))
                    .toList();
        }

        if ("CON_VEHICULO".equals(tipoNormalizado)) {
            return vehiculoRepository.findByVisitante_IdAndEstadoOrderByFechaRegistroDesc(visitante.getId(), "ACTIVO").stream()
                    .map(vehiculo -> Map.of(
                            "valor", vehiculo.getPlaca(),
                            "texto", vehiculo.getPlaca() + " - " + vehiculo.getTipoVehiculo()
                                    + (vehiculo.getMarca() != null ? " - " + vehiculo.getMarca() : "")
                    ))
                    .toList();
        }

        return List.of();
    }

    private Visitante buscarVisitante(String identificador) {
        String valor = identificador == null ? "" : identificador.trim();
        return visitanteRepository.findByCodigoVisitante(valor)
                .or(() -> visitanteRepository.findByNumeroDocumento(valor))
                .orElseThrow(() -> new RuntimeException("No existe personal con ese codigo o documento."));
    }

    private Visitante buscarVisitantePorQr(String qrToken) {
        String valor = qrToken == null ? "" : qrToken.trim();
        return visitanteRepository.findByQrToken(valor)
                .orElseThrow(() -> new RuntimeException("No existe personal asociado al codigo QR suministrado."));
    }

    private void validarVisitanteActivo(Visitante visitante) {
        if (!"ACTIVO".equalsIgnoreCase(visitante.getEstado())) {
            throw new RuntimeException("El personal seleccionado esta inactivo y no puede registrar ingresos.");
        }
    }

    private void validarIngresoActivo(Integer idVisitante) {
        ingresoRepository.findByVisitante_IdAndEstadoIngreso(idVisitante, "ACTIVO")
                .ifPresent(ingreso -> {
                    throw new RuntimeException("El personal ya tiene un ingreso activo. Debes cerrar la salida antes de registrar otro.");
                });
    }

    private Equipo buscarEquipoActivoDelVisitante(Visitante visitante, String referenciaActivo) {
        String referencia = normalizarReferencia(referenciaActivo, "Debes ingresar el serial del equipo.");
        return equipoRepository.findBySerial(referencia)
                .filter(equipo -> equipo.getVisitante().getId().equals(visitante.getId()))
                .filter(equipo -> "ACTIVO".equalsIgnoreCase(equipo.getEstado()))
                .orElseThrow(() -> new RuntimeException("No existe un equipo activo con ese serial para el personal indicado."));
    }

    private Vehiculo buscarVehiculoActivoDelVisitante(Visitante visitante, String referenciaActivo) {
        String referencia = normalizarReferencia(referenciaActivo, "Debes ingresar la placa o serial del vehiculo.");
        return vehiculoRepository.findByPlaca(referencia)
                .filter(vehiculo -> vehiculo.getVisitante().getId().equals(visitante.getId()))
                .filter(vehiculo -> "ACTIVO".equalsIgnoreCase(vehiculo.getEstado()))
                .orElseThrow(() -> new RuntimeException("No existe un vehiculo activo con esa placa o serial para el personal indicado."));
    }

    private String normalizarTipoIngreso(String tipoIngreso) {
        String tipoNormalizado = tipoIngreso == null ? "" : tipoIngreso.trim().toUpperCase();
        if (!List.of("PEATONAL", "CON_EQUIPO", "CON_VEHICULO").contains(tipoNormalizado)) {
            throw new RuntimeException("El tipo de ingreso seleccionado no es valido.");
        }
        return tipoNormalizado;
    }

    private String normalizarReferencia(String referenciaActivo, String mensajeError) {
        if (referenciaActivo == null || referenciaActivo.isBlank()) {
            throw new RuntimeException(mensajeError);
        }
        return referenciaActivo.trim().toUpperCase();
    }

    private String normalizarTextoOpcional(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }

    private String normalizarMotivoVisita(String valor) {
        String texto = normalizarTextoOpcional(valor);
        if (texto == null || !texto.contains(",")) {
            return texto;
        }

        LinkedHashSet<String> partes = Arrays.stream(texto.split(","))
                .map(String::trim)
                .filter(parte -> !parte.isBlank())
                .collect(Collectors.toCollection(LinkedHashSet::new));

        if (partes.isEmpty()) {
            return null;
        }

        return String.join(", ", partes);
    }

    private String construirDescripcionEquipo(Equipo equipo) {
        StringBuilder descripcion = new StringBuilder(equipo.getTipoEquipo());
        if (equipo.getMarca() != null) {
            descripcion.append(" - ").append(equipo.getMarca());
        }
        if (equipo.getModelo() != null) {
            descripcion.append(" ").append(equipo.getModelo());
        }
        return descripcion.toString();
    }
}
