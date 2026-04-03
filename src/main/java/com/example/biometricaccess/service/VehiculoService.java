package com.example.biometricaccess.service;

import com.example.biometricaccess.model.Vehiculo;
import com.example.biometricaccess.model.Visitante;
import com.example.biometricaccess.repository.VehiculoRepository;
import com.example.biometricaccess.repository.VisitanteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VehiculoService {

    private final VehiculoRepository vehiculoRepository;
    private final VisitanteRepository visitanteRepository;

    public List<Vehiculo> listar() {
        return vehiculoRepository.findAll().stream()
                .sorted(Comparator
                        .comparing((Vehiculo v) -> "INACTIVO".equalsIgnoreCase(v.getEstado()) ? 1 : 0)
                        .thenComparing(Vehiculo::getFechaRegistro, Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    public List<Vehiculo> buscar(String filtro) {
        if (filtro == null || filtro.isBlank()) {
            return listar();
        }
        return vehiculoRepository.buscarPorFiltro(filtro.trim());
    }

    public Vehiculo obtenerPorId(Integer idVehiculo) {
        return vehiculoRepository.findById(idVehiculo)
                .orElseThrow(() -> new RuntimeException("Vehiculo no encontrado."));
    }

    public Visitante obtenerVisitantePorIdentificador(String identificadorVisitante) {
        return buscarVisitante(identificadorVisitante);
    }

    public Vehiculo crearVehiculo(String identificadorVisitante,
                                  String tipoVehiculo,
                                  String placa,
                                  String marca,
                                  String modelo,
                                  String color,
                                  String observaciones) {
        validarPlacaUnica(placa, null);
        Visitante visitante = buscarVisitante(identificadorVisitante);

        Vehiculo vehiculo = Vehiculo.builder()
                .visitante(visitante)
                .tipoVehiculo(tipoVehiculo.trim())
                .placa(placa.trim().toUpperCase())
                .marca(normalizarTextoOpcional(marca))
                .modelo(normalizarTextoOpcional(modelo))
                .color(normalizarTextoOpcional(color))
                .estado("ACTIVO")
                .observaciones(normalizarTextoOpcional(observaciones))
                .fechaRegistro(LocalDateTime.now())
                .build();

        return vehiculoRepository.save(vehiculo);
    }

    public Vehiculo actualizarVehiculo(Integer idVehiculo,
                                       String identificadorVisitante,
                                       String tipoVehiculo,
                                       String placa,
                                       String marca,
                                       String modelo,
                                       String color,
                                       String observaciones,
                                       String estado) {
        Vehiculo vehiculo = obtenerPorId(idVehiculo);
        validarPlacaUnica(placa, idVehiculo);
        Visitante visitante = buscarVisitante(identificadorVisitante);

        vehiculo.setVisitante(visitante);
        vehiculo.setTipoVehiculo(tipoVehiculo.trim());
        vehiculo.setPlaca(placa.trim().toUpperCase());
        vehiculo.setMarca(normalizarTextoOpcional(marca));
        vehiculo.setModelo(normalizarTextoOpcional(modelo));
        vehiculo.setColor(normalizarTextoOpcional(color));
        vehiculo.setObservaciones(normalizarTextoOpcional(observaciones));
        vehiculo.setEstado((estado == null || estado.isBlank()) ? "ACTIVO" : estado.trim().toUpperCase());

        return vehiculoRepository.save(vehiculo);
    }

    public void inhabilitarVehiculo(Integer idVehiculo) {
        Vehiculo vehiculo = obtenerPorId(idVehiculo);
        vehiculo.setEstado("INACTIVO");
        vehiculoRepository.save(vehiculo);
    }

    private Visitante buscarVisitante(String identificador) {
        String valor = identificador == null ? "" : identificador.trim();
        return visitanteRepository.findByCodigoVisitante(valor)
                .or(() -> visitanteRepository.findByNumeroDocumento(valor))
                .orElseThrow(() -> new RuntimeException("No existe un visitante con ese codigo o documento."));
    }

    private void validarPlacaUnica(String placa, Integer idActual) {
        String placaNormalizada = placa.trim().toUpperCase();
        vehiculoRepository.findByPlaca(placaNormalizada)
                .filter(existente -> idActual == null || !existente.getId().equals(idActual))
                .ifPresent(existente -> {
                    throw new RuntimeException("Ya existe un vehiculo registrado con esa placa.");
                });
    }

    private String normalizarTextoOpcional(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}

