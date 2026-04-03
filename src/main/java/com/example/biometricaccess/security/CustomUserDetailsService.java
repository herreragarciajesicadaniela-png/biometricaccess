package com.example.biometricaccess.security;

import com.example.biometricaccess.model.Usuario;
import com.example.biometricaccess.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Usuario u = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no registrado: " + username));

        boolean enabled = "ACTIVO".equalsIgnoreCase(u.getEstado());
        boolean accountNonLocked = !"BLOQUEADO".equalsIgnoreCase(u.getEstado());

        var authority = new SimpleGrantedAuthority("ROLE_" + u.getRol().getNombre().toUpperCase());

        return org.springframework.security.core.userdetails.User
                .withUsername(u.getUsername())
                .password(u.getPasswordHash() == null ? "" : u.getPasswordHash())
                .authorities(authority)
                .disabled(!enabled)
                .accountLocked(!accountNonLocked)
                .build();
    }
}


