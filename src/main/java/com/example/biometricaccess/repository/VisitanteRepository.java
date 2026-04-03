package com.example.biometricaccess.repository;

import com.example.biometricaccess.model.Visitante;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface VisitanteRepository extends JpaRepository<Visitante, Integer> {
    Optional<Visitante> findByNumeroDocumento(String numeroDocumento);
    Optional<Visitante> findByCodigoVisitante(String codigoVisitante);
    Optional<Visitante> findByQrToken(String qrToken);
    Optional<Visitante> findByEmail(String email);
    long countByEstado(String estado);

    @Query("""
            select v from Visitante v
            where lower(v.codigoVisitante) like lower(concat('%', :filtro, '%'))
               or lower(v.nombres) like lower(concat('%', :filtro, '%'))
               or lower(v.apellidos) like lower(concat('%', :filtro, '%'))
               or lower(coalesce(v.email, '')) like lower(concat('%', :filtro, '%'))
               or v.numeroDocumento like concat('%', :filtro, '%')
            order by
              case when v.estado = 'INACTIVO' then 1 else 0 end,
              v.fechaRegistro desc
            """)
    List<Visitante> buscarPorFiltro(String filtro);

    @Query("""
            select v from Visitante v
            where (:perfil is null or v.perfil = :perfil)
              and (:estado is null or v.estado = :estado)
              and (:fechaDesde is null or v.fechaRegistro >= :fechaDesde)
              and (:fechaHasta is null or v.fechaRegistro <= :fechaHasta)
            order by
              case when v.estado = 'INACTIVO' then 1 else 0 end,
              v.fechaRegistro desc
            """)
    List<Visitante> buscarParaReporte(@Param("perfil") String perfil,
                                      @Param("estado") String estado,
                                      @Param("fechaDesde") java.time.LocalDateTime fechaDesde,
                                      @Param("fechaHasta") java.time.LocalDateTime fechaHasta);

    @Query("select coalesce(max(v.id), 0) from Visitante v")
    Integer findMaxId();

    @Query("""
            select v.perfil, count(v)
            from Visitante v
            group by v.perfil
            order by v.perfil
            """)
    List<Object[]> contarPorPerfil();

    @Query("""
            select distinct trim(v.email)
            from Visitante v
            where v.email is not null
              and trim(v.email) <> ''
              and (:soloActivos = false or v.estado = 'ACTIVO')
            order by trim(v.email)
            """)
    List<String> obtenerCorreosDisponibles(@Param("soloActivos") boolean soloActivos);
}


