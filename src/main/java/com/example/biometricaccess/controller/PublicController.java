package com.example.biometricaccess.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PublicController {

    @GetMapping({"/", "/index"})
    public String index() { return "index"; }

    @GetMapping("/quienes")
    public String quienes() { return "quienes"; }

    @GetMapping("/servicios")
    public String servicios() { return "servicios"; }

    @GetMapping("/contacto")
    public String contacto() { return "contacto"; }
}


