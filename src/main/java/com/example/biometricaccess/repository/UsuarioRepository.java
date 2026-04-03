package com.example.biometricaccess.repository;

import com.example.biometricaccess.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
    Optional<Usuario> findByEmail(String email);
    Optional<Usuario> findByUsername(String username);
    Optional<Usuario> findByUsernameIgnoreCaseOrEmailIgnoreCase(String username, String email);
    Optional<Usuario> findByNumeroDocumento(String numeroDocumento);
    long countByEmailStartingWith(String emailBase);
    long countByUsernameStartingWith(String usernameBase);

    @Query("""
            select u from Usuario u
            where lower(u.nombres) like lower(concat('%', :filtro, '%'))
               or lower(u.apellidos) like lower(concat('%', :filtro, '%'))
               or lower(u.username) like lower(concat('%', :filtro, '%'))
               or lower(u.email) like lower(concat('%', :filtro, '%'))
               or u.numeroDocumento like concat('%', :filtro, '%')
            order by
              case when u.estado = 'INACTIVO' then 1 else 0 end,
              u.fechaCreacion desc
            """)
    List<Usuario> buscarPorFiltro(String filtro);

    @Query("""
            select distinct trim(u.email)
            from Usuario u
            where u.email is not null
              and trim(u.email) <> ''
              and (:soloActivos = false or u.estado = 'ACTIVO')
            order by trim(u.email)
            """)
    List<String> obtenerCorreosDisponibles(@Param("soloActivos") boolean soloActivos);
}
