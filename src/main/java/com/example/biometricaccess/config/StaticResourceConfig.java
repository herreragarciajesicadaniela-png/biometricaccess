package com.example.biometricaccess.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;

@Configuration
public class StaticResourceConfig implements WebMvcConfigurer {

    private static final String UPLOADS_PATTERN = "/uploads/**";
    private static final String UBICACION_LEGADA = Path.of("src", "main", "resources", "static", "uploads")
            .toAbsolutePath()
            .normalize()
            .toUri()
            .toString();

    private final String ubicacionActual;
    private final PrimerAccesoInterceptor primerAccesoInterceptor;

    public StaticResourceConfig(@Value("${app.storage.root:uploads}") String storageRoot,
                                PrimerAccesoInterceptor primerAccesoInterceptor) {
        this.ubicacionActual = Path.of(storageRoot).toAbsolutePath().normalize().toUri().toString();
        this.primerAccesoInterceptor = primerAccesoInterceptor;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler(UPLOADS_PATTERN)
                .addResourceLocations(ubicacionActual, UBICACION_LEGADA);
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(primerAccesoInterceptor);
    }
}
