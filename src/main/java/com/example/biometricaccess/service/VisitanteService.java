package com.example.biometricaccess.service;

import com.example.biometricaccess.model.Visitante;
import com.example.biometricaccess.repository.VisitanteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VisitanteService {

    private final VisitanteRepository visitanteRepository;

    public List<Visitante> listar() {
        return visitanteRepository.findAll().stream()
                .sorted(Comparator
                        .comparing((Visitante v) -> "INACTIVO".equalsIgnoreCase(v.getEstado()) ? 1 : 0)
                        .thenComparing(Visitante::getFechaRegistro, Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    public List<Visitante> buscar(String filtro) {
        if (filtro == null || filtro.isBlank()) {
            return listar();
        }
        return visitanteRepository.buscarPorFiltro(filtro.trim());
    }

    public Visitante obtenerPorId(Integer idVisitante) {
        return visitanteRepository.findById(idVisitante)
                .orElseThrow(() -> new RuntimeException("Personal no encontrado."));
    }

    public Visitante obtenerPorQrToken(String qrToken) {
        String tokenNormalizado = qrToken == null ? "" : qrToken.trim();
        return visitanteRepository.findByQrToken(tokenNormalizado)
                .orElseThrow(() -> new RuntimeException("No existe personal asociado al codigo QR suministrado."));
    }

    public Visitante crearVisitante(String tipoDocumento,
                                    String numeroDocumento,
                                    String nombres,
                                    String apellidos,
                                    String perfil,
                                    String empresaDependencia,
                                    String telefono,
                                    String email) {
        validarDocumentoUnico(numeroDocumento, null);
        String emailNormalizado = normalizarEmail(email);
        validarEmailUnico(emailNormalizado, null);

        Visitante visitante = Visitante.builder()
                .codigoVisitante(generarCodigoVisitante())
                .tipoDocumento(tipoDocumento.trim().toUpperCase())
                .numeroDocumento(numeroDocumento.trim())
                .nombres(nombres.trim())
                .apellidos(apellidos.trim())
                .perfil(perfilNormalizado(perfil))
                .empresaDependencia(normalizarEmpresaDependencia(perfil, empresaDependencia))
                .telefono(normalizarTextoOpcional(telefono))
                .email(emailNormalizado)
                .qrToken(generarQrToken())
                .estado("ACTIVO")
                .fechaRegistro(LocalDateTime.now())
                .fechaActualizacion(LocalDateTime.now())
                .build();

        return visitanteRepository.save(visitante);
    }

    public Visitante actualizarVisitante(Integer idVisitante,
                                         String tipoDocumento,
                                         String numeroDocumento,
                                         String nombres,
                                         String apellidos,
                                         String perfil,
                                         String empresaDependencia,
                                         String telefono,
                                         String email,
                                         String estado) {
        Visitante visitante = obtenerPorId(idVisitante);
        validarDocumentoUnico(numeroDocumento, idVisitante);
        String emailNormalizado = normalizarEmail(email);
        validarEmailUnico(emailNormalizado, idVisitante);

        visitante.setTipoDocumento(tipoDocumento.trim().toUpperCase());
        visitante.setNumeroDocumento(numeroDocumento.trim());
        visitante.setNombres(nombres.trim());
        visitante.setApellidos(apellidos.trim());
        visitante.setPerfil(perfilNormalizado(perfil));
        visitante.setEmpresaDependencia(normalizarEmpresaDependencia(perfil, empresaDependencia));
        visitante.setTelefono(normalizarTextoOpcional(telefono));
        visitante.setEmail(emailNormalizado);
        if (visitante.getQrToken() == null || visitante.getQrToken().isBlank()) {
            visitante.setQrToken(generarQrToken());
        }
        visitante.setEstado((estado == null || estado.isBlank()) ? "ACTIVO" : estado.trim().toUpperCase());
        visitante.setFechaActualizacion(LocalDateTime.now());

        return visitanteRepository.save(visitante);
    }

    public void inhabilitarVisitante(Integer idVisitante) {
        Visitante visitante = obtenerPorId(idVisitante);
        visitante.setEstado("INACTIVO");
        visitante.setFechaActualizacion(LocalDateTime.now());
        visitanteRepository.save(visitante);
    }

    public String generarCodigoVisitante() {
        int siguiente = visitanteRepository.findMaxId() + 1;
        return "VIS-%06d".formatted(siguiente);
    }

    public String generarQrToken() {
        return "PER-" + UUID.randomUUID().toString();
    }

    private void validarDocumentoUnico(String numeroDocumento, Integer idActual) {
        visitanteRepository.findByNumeroDocumento(numeroDocumento.trim())
                .filter(existente -> idActual == null || !existente.getId().equals(idActual))
                .ifPresent(existente -> {
                    throw new RuntimeException("Ya existe personal con ese numero de documento.");
                });
    }

    private void validarEmailUnico(String email, Integer idActual) {
        if (email == null) {
            return;
        }

        visitanteRepository.findByEmail(email)
                .filter(existente -> idActual == null || !existente.getId().equals(idActual))
                .ifPresent(existente -> {
                    throw new RuntimeException("Ya existe personal con ese correo.");
                });
    }

    private String normalizarEmail(String email) {
        if (email == null || email.isBlank()) {
            return null;
        }
        return email.trim().toLowerCase();
    }

    private String normalizarTextoOpcional(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }

    private String perfilNormalizado(String perfil) {
        return perfil == null ? "" : perfil.trim().toUpperCase();
    }

    private String normalizarEmpresaDependencia(String perfil, String empresaDependencia) {
        return "VISITANTE".equalsIgnoreCase(perfilNormalizado(perfil))
                ? normalizarTextoOpcional(empresaDependencia)
                : null;
    }
}



