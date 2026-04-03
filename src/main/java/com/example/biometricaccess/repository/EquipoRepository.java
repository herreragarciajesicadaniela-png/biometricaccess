package com.example.biometricaccess.repository;

import com.example.biometricaccess.model.Equipo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EquipoRepository extends JpaRepository<Equipo, Integer> {
    Optional<Equipo> findBySerial(String serial);
    List<Equipo> findByVisitante_IdAndEstadoOrderByFechaRegistroDesc(Integer idVisitante, String estado);
    long countByEstado(String estado);

    @Query("""
            select e from Equipo e
            where lower(e.serial) like lower(concat('%', :filtro, '%'))
               or lower(e.tipoEquipo) like lower(concat('%', :filtro, '%'))
               or lower(coalesce(e.marca, '')) like lower(concat('%', :filtro, '%'))
               or lower(coalesce(e.modelo, '')) like lower(concat('%', :filtro, '%'))
               or lower(coalesce(e.color, '')) like lower(concat('%', :filtro, '%'))
               or lower(e.visitante.codigoVisitante) like lower(concat('%', :filtro, '%'))
               or lower(e.visitante.numeroDocumento) like lower(concat('%', :filtro, '%'))
               or lower(e.visitante.nombres) like lower(concat('%', :filtro, '%'))
               or lower(e.visitante.apellidos) like lower(concat('%', :filtro, '%'))
            order by
              case when e.estado = 'INACTIVO' then 1 else 0 end,
              e.fechaRegistro desc
            """)
    List<Equipo> buscarPorFiltro(String filtro);

    @Query("""
            select e from Equipo e
            where (:tipoEquipo is null or e.tipoEquipo = :tipoEquipo)
              and (:estado is null or e.estado = :estado)
              and (:identificadorVisitante is null
                   or lower(e.visitante.codigoVisitante) like lower(concat('%', :identificadorVisitante, '%'))
                   or e.visitante.numeroDocumento like concat('%', :identificadorVisitante, '%')
                   or lower(e.visitante.nombres) like lower(concat('%', :identificadorVisitante, '%'))
                   or lower(e.visitante.apellidos) like lower(concat('%', :identificadorVisitante, '%')))
            order by
              case when e.estado = 'INACTIVO' then 1 else 0 end,
              e.fechaRegistro desc
            """)
    List<Equipo> buscarParaReporte(@Param("tipoEquipo") String tipoEquipo,
                                   @Param("estado") String estado,
                                   @Param("identificadorVisitante") String identificadorVisitante);

    @Query("""
            select e.tipoEquipo, count(e)
            from Equipo e
            group by e.tipoEquipo
            order by e.tipoEquipo
            """)
    List<Object[]> contarPorTipoEquipo();
}

