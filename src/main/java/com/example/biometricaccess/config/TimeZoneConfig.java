package com.example.biometricaccess.config;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import java.util.TimeZone;

@Configuration
public class TimeZoneConfig {

    private final String appTimeZone;

    public TimeZoneConfig(@Value("${app.timezone:America/Bogota}") String appTimeZone) {
        this.appTimeZone = appTimeZone;
    }

    @PostConstruct
    public void configureDefaultTimeZone() {
        TimeZone.setDefault(TimeZone.getTimeZone(appTimeZone));
    }
}
