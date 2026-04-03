package com.example.biometricaccess.service;

import com.example.biometricaccess.model.Equipo;
import com.example.biometricaccess.model.Visitante;
import com.example.biometricaccess.repository.EquipoRepository;
import com.example.biometricaccess.repository.VisitanteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EquipoService {

    private final EquipoRepository equipoRepository;
    private final VisitanteRepository visitanteRepository;

    public List<Equipo> listar() {
        return equipoRepository.findAll().stream()
                .sorted(Comparator
                        .comparing((Equipo e) -> "INACTIVO".equalsIgnoreCase(e.getEstado()) ? 1 : 0)
                        .thenComparing(Equipo::getFechaRegistro, Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    public List<Equipo> buscar(String filtro) {
        if (filtro == null || filtro.isBlank()) {
            return listar();
        }
        return equipoRepository.buscarPorFiltro(filtro.trim());
    }

    public Equipo obtenerPorId(Integer idEquipo) {
        return equipoRepository.findById(idEquipo)
                .orElseThrow(() -> new RuntimeException("Equipo no encontrado."));
    }

    public Visitante obtenerVisitantePorIdentificador(String identificadorVisitante) {
        return buscarVisitante(identificadorVisitante);
    }

    public Equipo crearEquipo(String identificadorVisitante,
                              String tipoEquipo,
                              String marca,
                              String modelo,
                              String serial,
                              String color,
                              String observaciones) {
        validarSerialUnico(serial, null);
        Visitante visitante = buscarVisitante(identificadorVisitante);

        Equipo equipo = Equipo.builder()
                .visitante(visitante)
                .tipoEquipo(tipoEquipo.trim())
                .marca(normalizarTextoOpcional(marca))
                .modelo(normalizarTextoOpcional(modelo))
                .serial(serial.trim().toUpperCase())
                .color(normalizarTextoOpcional(color))
                .estado("ACTIVO")
                .observaciones(normalizarTextoOpcional(observaciones))
                .fechaRegistro(LocalDateTime.now())
                .build();

        return equipoRepository.save(equipo);
    }

    public Equipo actualizarEquipo(Integer idEquipo,
                                   String identificadorVisitante,
                                   String tipoEquipo,
                                   String marca,
                                   String modelo,
                                   String serial,
                                   String color,
                                   String observaciones,
                                   String estado) {
        Equipo equipo = obtenerPorId(idEquipo);
        validarSerialUnico(serial, idEquipo);
        Visitante visitante = buscarVisitante(identificadorVisitante);

        equipo.setVisitante(visitante);
        equipo.setTipoEquipo(tipoEquipo.trim());
        equipo.setMarca(normalizarTextoOpcional(marca));
        equipo.setModelo(normalizarTextoOpcional(modelo));
        equipo.setSerial(serial.trim().toUpperCase());
        equipo.setColor(normalizarTextoOpcional(color));
        equipo.setObservaciones(normalizarTextoOpcional(observaciones));
        equipo.setEstado((estado == null || estado.isBlank()) ? "ACTIVO" : estado.trim().toUpperCase());

        return equipoRepository.save(equipo);
    }

    public void inhabilitarEquipo(Integer idEquipo) {
        Equipo equipo = obtenerPorId(idEquipo);
        equipo.setEstado("INACTIVO");
        equipoRepository.save(equipo);
    }

    public Equipo guardar(Equipo equipo) {
        equipo.setEstado(equipo.getEstado() == null || equipo.getEstado().isBlank() ? "ACTIVO" : equipo.getEstado());
        equipo.setFechaRegistro(LocalDateTime.now());
        return equipoRepository.save(equipo);
    }

    private Visitante buscarVisitante(String identificador) {
        String valor = identificador == null ? "" : identificador.trim();
        return visitanteRepository.findByCodigoVisitante(valor)
                .or(() -> visitanteRepository.findByNumeroDocumento(valor))
                .orElseThrow(() -> new RuntimeException("No existe un visitante con ese codigo o documento."));
    }

    private void validarSerialUnico(String serial, Integer idActual) {
        String serialNormalizado = serial.trim().toUpperCase();
        equipoRepository.findBySerial(serialNormalizado)
                .filter(existente -> idActual == null || !existente.getId().equals(idActual))
                .ifPresent(existente -> {
                    throw new RuntimeException("Ya existe un equipo registrado con ese serial.");
                });
    }

    private String normalizarTextoOpcional(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}

