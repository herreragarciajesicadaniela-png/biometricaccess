package com.example.biometricaccess.config;

import com.example.biometricaccess.model.Usuario;
import com.example.biometricaccess.service.UsuarioService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
@RequiredArgsConstructor
public class PrimerAccesoInterceptor implements HandlerInterceptor {

    private final UsuarioService usuarioService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || authentication instanceof AnonymousAuthenticationToken) {
            return true;
        }

        String ruta = request.getRequestURI();
        if (ruta.startsWith("/primer-acceso")
                || ruta.startsWith("/logout")
                || ruta.startsWith("/css/")
                || ruta.startsWith("/js/")
                || ruta.startsWith("/img/")
                || ruta.startsWith("/uploads/")
                || ruta.startsWith("/error")
                || ruta.startsWith("/403")
                || ruta.startsWith("/404")
                || ruta.startsWith("/500")) {
            return true;
        }

        Usuario usuario = usuarioService.obtenerPorUsername(authentication.getName());
        if (Boolean.TRUE.equals(usuario.getDebeCambiarPassword())) {
            response.sendRedirect("/primer-acceso");
            return false;
        }

        return true;
    }
}
