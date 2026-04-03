package com.example.biometricaccess.repository;

import com.example.biometricaccess.model.Vehiculo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface VehiculoRepository extends JpaRepository<Vehiculo, Integer> {

    Optional<Vehiculo> findByPlaca(String placa);
    List<Vehiculo> findByVisitante_IdAndEstadoOrderByFechaRegistroDesc(Integer idVisitante, String estado);
    long countByEstado(String estado);

    @Query("""
            select v from Vehiculo v
            where lower(v.placa) like lower(concat('%', :filtro, '%'))
               or lower(v.tipoVehiculo) like lower(concat('%', :filtro, '%'))
               or lower(coalesce(v.marca, '')) like lower(concat('%', :filtro, '%'))
               or lower(coalesce(v.modelo, '')) like lower(concat('%', :filtro, '%'))
               or lower(coalesce(v.color, '')) like lower(concat('%', :filtro, '%'))
               or lower(v.visitante.codigoVisitante) like lower(concat('%', :filtro, '%'))
               or lower(v.visitante.numeroDocumento) like lower(concat('%', :filtro, '%'))
               or lower(v.visitante.nombres) like lower(concat('%', :filtro, '%'))
               or lower(v.visitante.apellidos) like lower(concat('%', :filtro, '%'))
            order by
              case when v.estado = 'INACTIVO' then 1 else 0 end,
              v.fechaRegistro desc
            """)
    List<Vehiculo> buscarPorFiltro(String filtro);

    @Query("""
            select v from Vehiculo v
            where (:tipoVehiculo is null or v.tipoVehiculo = :tipoVehiculo)
              and (:estado is null or v.estado = :estado)
              and (:identificadorVisitante is null
                   or lower(v.visitante.codigoVisitante) like lower(concat('%', :identificadorVisitante, '%'))
                   or v.visitante.numeroDocumento like concat('%', :identificadorVisitante, '%')
                   or lower(v.visitante.nombres) like lower(concat('%', :identificadorVisitante, '%'))
                   or lower(v.visitante.apellidos) like lower(concat('%', :identificadorVisitante, '%')))
            order by
              case when v.estado = 'INACTIVO' then 1 else 0 end,
              v.fechaRegistro desc
            """)
    List<Vehiculo> buscarParaReporte(@Param("tipoVehiculo") String tipoVehiculo,
                                     @Param("estado") String estado,
                                     @Param("identificadorVisitante") String identificadorVisitante);

    @Query("""
            select v.tipoVehiculo, count(v)
            from Vehiculo v
            group by v.tipoVehiculo
            order by v.tipoVehiculo
            """)
    List<Object[]> contarPorTipoVehiculo();
}


