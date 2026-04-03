package com.example.biometricaccess.repository;

import com.example.biometricaccess.model.Ingreso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface IngresoRepository extends JpaRepository<Ingreso, Long> {
    Optional<Ingreso> findByVisitante_IdAndEstadoIngreso(Integer idVisitante, String estadoIngreso);

    @Query("""
            select i from Ingreso i
            where lower(i.visitante.codigoVisitante) like lower(concat('%', :filtro, '%'))
               or i.visitante.numeroDocumento like concat('%', :filtro, '%')
               or lower(i.visitante.nombres) like lower(concat('%', :filtro, '%'))
               or lower(i.visitante.apellidos) like lower(concat('%', :filtro, '%'))
               or lower(i.usuarioRegistra.nombres) like lower(concat('%', :filtro, '%'))
               or lower(i.usuarioRegistra.apellidos) like lower(concat('%', :filtro, '%'))
               or lower(i.tipoIngreso) like lower(concat('%', :filtro, '%'))
               or lower(i.estadoIngreso) like lower(concat('%', :filtro, '%'))
               or lower(coalesce(i.motivoVisita, '')) like lower(concat('%', :filtro, '%'))
               or lower(coalesce(i.observaciones, '')) like lower(concat('%', :filtro, '%'))
               or lower(coalesce(i.equipo.serial, '')) like lower(concat('%', :filtro, '%'))
               or lower(coalesce(i.vehiculo.placa, '')) like lower(concat('%', :filtro, '%'))
            order by
              case when i.estadoIngreso = 'FINALIZADO' then 1 else 0 end,
              i.fechaHoraIngreso desc
            """)
    List<Ingreso> buscarPorFiltro(String filtro);

    @Query("""
            select i from Ingreso i
            where (:fechaDesde is null or i.fechaHoraIngreso >= :fechaDesde)
              and (:fechaHasta is null or i.fechaHoraIngreso <= :fechaHasta)
              and (:tipoIngreso is null or i.tipoIngreso = :tipoIngreso)
              and (:estadoIngreso is null or i.estadoIngreso = :estadoIngreso)
              and (:identificadorVisitante is null
                   or lower(i.visitante.codigoVisitante) like lower(concat('%', :identificadorVisitante, '%'))
                   or i.visitante.numeroDocumento like concat('%', :identificadorVisitante, '%')
                   or lower(i.visitante.nombres) like lower(concat('%', :identificadorVisitante, '%'))
                   or lower(i.visitante.apellidos) like lower(concat('%', :identificadorVisitante, '%')))
            order by
              case when i.estadoIngreso = 'FINALIZADO' then 1 else 0 end,
              i.fechaHoraIngreso desc
            """)
    List<Ingreso> buscarParaReporte(@Param("fechaDesde") LocalDateTime fechaDesde,
                                    @Param("fechaHasta") LocalDateTime fechaHasta,
                                    @Param("tipoIngreso") String tipoIngreso,
                                    @Param("estadoIngreso") String estadoIngreso,
                                    @Param("identificadorVisitante") String identificadorVisitante);

    @Query("""
            select i.tipoIngreso, count(i)
            from Ingreso i
            group by i.tipoIngreso
            order by i.tipoIngreso
            """)
    List<Object[]> contarPorTipoIngreso();

    @Query("""
            select i.estadoIngreso, count(i)
            from Ingreso i
            group by i.estadoIngreso
            order by i.estadoIngreso
            """)
    List<Object[]> contarPorEstadoIngreso();
}

