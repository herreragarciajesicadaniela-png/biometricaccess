package com.example.biometricaccess.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.example.biometricaccess.repository.UsuarioRepository;
import com.example.biometricaccess.repository.VisitanteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.mail.javamail.MimeMessageHelper;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class CorreoMasivoService {

    private final JavaMailSender javaMailSender;
    private final UsuarioRepository usuarioRepository;
    private final VisitanteRepository visitanteRepository;

    @Value("${spring.mail.host:}")
    private String mailHost;

    @Value("${spring.mail.username:}")
    private String mailUsername;

    @Value("${app.mail.from:}")
    private String mailFrom;

    @Value("${app.mail.sender-name:Biometric Access}")
    private String mailSenderName;

    @Value("${app.brevo.api.key:}")
    private String brevoApiKey;

    @Value("${app.brevo.api.url:https://api.brevo.com/v3/smtp/email}")
    private String brevoApiUrl;

    private final RestClient restClient = RestClient.builder().build();

    public Map<String, Integer> obtenerResumenDestinatarios() {
        Map<String, Integer> resumen = new LinkedHashMap<>();
        resumen.put("usuariosActivos", usuarioRepository.obtenerCorreosDisponibles(true).size());
        resumen.put("visitantesActivos", visitanteRepository.obtenerCorreosDisponibles(true).size());
        resumen.put("usuariosTodos", usuarioRepository.obtenerCorreosDisponibles(false).size());
        resumen.put("visitantesTodos", visitanteRepository.obtenerCorreosDisponibles(false).size());
        return resumen;
    }

    public int enviarCorreoMasivo(String destino, boolean soloActivos, String asunto, String mensaje) {
        validarConfiguracion();

        String asuntoNormalizado = asunto == null ? "" : asunto.trim();
        String mensajeNormalizado = mensaje == null ? "" : mensaje.trim();

        if (asuntoNormalizado.isBlank()) {
            throw new RuntimeException("Debes ingresar el asunto del correo.");
        }
        if (mensajeNormalizado.isBlank()) {
            throw new RuntimeException("Debes ingresar el mensaje del correo.");
        }

        Set<String> destinatarios = obtenerDestinatarios(destino, soloActivos);
        if (destinatarios.isEmpty()) {
            throw new RuntimeException("No hay destinatarios disponibles para el filtro seleccionado.");
        }

        for (String correo : destinatarios) {
            enviarCorreoSimple(correo, asuntoNormalizado, mensajeNormalizado,
                    "No fue posible enviar los correos. Verifica la configuracion SMTP y las credenciales.");
        }
        return destinatarios.size();
    }

    public void enviarCredencialesAcceso(String destinatario, String nombreCompleto, String username, String claveTemporal) {
        validarConfiguracion();

        if (destinatario == null || destinatario.isBlank()) {
            throw new RuntimeException("No se encontro un correo valido para enviar las credenciales del usuario.");
        }

        String mensaje = """
                Hola %s,

                Tu cuenta ha sido creada en Biometric Access.

                Usuario: %s
                Clave temporal: %s

                En tu primer ingreso el sistema te solicitara cambiar esta clave por una personal.
                """.formatted(
                nombreCompleto == null || nombreCompleto.isBlank() ? "usuario" : nombreCompleto.trim(),
                username == null ? "" : username.trim(),
                claveTemporal == null ? "" : claveTemporal.trim()
        );

        enviarCorreoSimple(destinatario, "Credenciales de acceso - Biometric Access", mensaje,
                "El usuario fue registrado, pero no fue posible enviar las credenciales al correo configurado.");
    }

    public void enviarRecuperacionPassword(String destinatario, String nombreCompleto, String username, String claveTemporal) {
        validarConfiguracion();

        if (destinatario == null || destinatario.isBlank()) {
            throw new RuntimeException("No se encontro un correo valido para enviar la recuperacion de contrasena.");
        }

        String mensaje = """
                Hola %s,

                Recibimos una solicitud de recuperacion de contrasena para tu cuenta en Biometric Access.

                Usuario: %s
                Nueva clave temporal: %s

                Al ingresar nuevamente, el sistema te pedira cambiar esta clave temporal por una definitiva.

                Si no solicitaste este cambio, informa al administrador del sistema.
                """.formatted(
                nombreCompleto == null || nombreCompleto.isBlank() ? "usuario" : nombreCompleto.trim(),
                username == null ? "" : username.trim(),
                claveTemporal == null ? "" : claveTemporal.trim()
        );

        enviarCorreoSimple(destinatario, "Recuperacion de contrasena - Biometric Access", mensaje,
                "Se genero una nueva clave temporal, pero no fue posible enviarla al correo del usuario.");
    }

    public void enviarQrAccesoPersonal(String destinatario, String nombreCompleto, String perfil, String qrToken) {
        validarConfiguracion();

        if (destinatario == null || destinatario.isBlank()) {
            throw new RuntimeException("No se encontro un correo valido para enviar el codigo QR del personal.");
        }
        if (qrToken == null || qrToken.isBlank()) {
            throw new RuntimeException("No fue posible generar el codigo QR del personal.");
        }

        byte[] qrBytes = generarQrPng(qrToken.trim());
        String nombre = nombreCompleto == null || nombreCompleto.isBlank() ? "personal registrado" : nombreCompleto.trim();
        String perfilNormalizado = perfil == null || perfil.isBlank() ? "PERSONAL" : perfil.trim();

        String html = """
                <div style="font-family:Segoe UI,Arial,sans-serif;color:#223245;line-height:1.5;">
                  <h2 style="margin-bottom:12px;color:#0d2e4f;">Tu codigo QR de acceso</h2>
                  <p>Hola <strong>%s</strong>,</p>
                  <p>Tu registro fue creado correctamente en <strong>Biometric Access</strong> con perfil <strong>%s</strong>.</p>
                  <p>Adjunto encontraras tu codigo QR personal. Presentalo en los siguientes ingresos para agilizar tu registro en porteria.</p>
                  <p>Si el sistema no puede leer la imagen, tambien puedes compartir este token de respaldo:</p>
                  <div style="display:inline-block;padding:10px 14px;border-radius:10px;background:#eef5fc;border:1px solid #d3e3f2;font-weight:700;color:#16385e;">%s</div>
                  <p style="margin-top:16px;">Biometric Access</p>
                </div>
                """.formatted(nombre, perfilNormalizado, qrToken.trim());

        enviarCorreoConAdjunto(
                destinatario,
                "Codigo QR de acceso - Biometric Access",
                html,
                qrBytes,
                "qr-acceso-%s.png".formatted(limpiarNombreArchivo(nombre)),
                "No fue posible enviar el codigo QR de acceso al correo configurado."
        );
    }

    private void enviarCorreoSimple(String destinatario, String asunto, String mensaje, String errorBase) {
        if (usaBrevoApi()) {
            enviarCorreoBrevoApi(destinatario, asunto, mensaje, errorBase);
            return;
        }

        try {
            SimpleMailMessage mail = new SimpleMailMessage();
            mail.setFrom(obtenerRemitente());
            mail.setTo(destinatario.trim());
            mail.setSubject(asunto);
            mail.setText(mensaje);
            javaMailSender.send(mail);
        } catch (MailException ex) {
            String detalle = ex.getMostSpecificCause() != null && ex.getMostSpecificCause().getMessage() != null
                    ? ex.getMostSpecificCause().getMessage()
                    : ex.getMessage();
            throw new RuntimeException(errorBase + " Detalle: " + (detalle == null ? "sin detalle disponible" : detalle));
        }
    }

    private void enviarCorreoConAdjunto(String destinatario,
                                        String asunto,
                                        String html,
                                        byte[] adjunto,
                                        String nombreAdjunto,
                                        String errorBase) {
        if (usaBrevoApi()) {
            enviarCorreoBrevoApiConAdjunto(destinatario, asunto, html, adjunto, nombreAdjunto, errorBase);
            return;
        }

        try {
            MimeMessage mimeMessage = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, StandardCharsets.UTF_8.name());
            helper.setFrom(obtenerRemitente());
            helper.setTo(destinatario.trim());
            helper.setSubject(asunto);
            helper.setText(html, true);
            helper.addAttachment(nombreAdjunto, new ByteArrayResource(adjunto), MediaType.IMAGE_PNG_VALUE);
            javaMailSender.send(mimeMessage);
        } catch (MessagingException | MailException ex) {
            String detalle = ex.getMessage();
            if (ex instanceof MailException mailException && mailException.getMostSpecificCause() != null
                    && mailException.getMostSpecificCause().getMessage() != null) {
                detalle = mailException.getMostSpecificCause().getMessage();
            }
            throw new RuntimeException(errorBase + " Detalle: " + (detalle == null ? "sin detalle disponible" : detalle));
        }
    }

    private void enviarCorreoBrevoApi(String destinatario, String asunto, String mensaje, String errorBase) {
        try {
            Map<String, Object> payload = new HashMap<>();
            payload.put("sender", Map.of(
                    "name", obtenerNombreRemitente(),
                    "email", obtenerRemitente()
            ));

            List<Map<String, String>> to = new ArrayList<>();
            to.add(Map.of("email", destinatario.trim()));
            payload.put("to", to);
            payload.put("subject", asunto);
            payload.put("textContent", mensaje);

            restClient.post()
                    .uri(obtenerBrevoApiUrl())
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON)
                    .header("api-key", brevoApiKey.trim())
                    .body(payload)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientResponseException ex) {
            String detalle = ex.getResponseBodyAsString();
            throw new RuntimeException(errorBase + " Detalle: " + (detalle == null || detalle.isBlank() ? ex.getMessage() : detalle));
        } catch (Exception ex) {
            throw new RuntimeException(errorBase + " Detalle: " + (ex.getMessage() == null ? "sin detalle disponible" : ex.getMessage()));
        }
    }

    private void enviarCorreoBrevoApiConAdjunto(String destinatario,
                                                String asunto,
                                                String html,
                                                byte[] adjunto,
                                                String nombreAdjunto,
                                                String errorBase) {
        try {
            Map<String, Object> payload = new HashMap<>();
            payload.put("sender", Map.of(
                    "name", obtenerNombreRemitente(),
                    "email", obtenerRemitente()
            ));
            payload.put("to", List.of(Map.of("email", destinatario.trim())));
            payload.put("subject", asunto);
            payload.put("htmlContent", html);
            payload.put("attachment", List.of(Map.of(
                    "name", nombreAdjunto,
                    "content", Base64.getEncoder().encodeToString(adjunto)
            )));

            restClient.post()
                    .uri(obtenerBrevoApiUrl())
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON)
                    .header("api-key", brevoApiKey.trim())
                    .body(payload)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientResponseException ex) {
            String detalle = ex.getResponseBodyAsString();
            throw new RuntimeException(errorBase + " Detalle: " + (detalle == null || detalle.isBlank() ? ex.getMessage() : detalle));
        } catch (Exception ex) {
            throw new RuntimeException(errorBase + " Detalle: " + (ex.getMessage() == null ? "sin detalle disponible" : ex.getMessage()));
        }
    }

    private Set<String> obtenerDestinatarios(String destino, boolean soloActivos) {
        String destinoNormalizado = destino == null ? "" : destino.trim().toUpperCase(Locale.ROOT);
        List<String> usuarios = usuarioRepository.obtenerCorreosDisponibles(soloActivos);
        List<String> visitantes = visitanteRepository.obtenerCorreosDisponibles(soloActivos);

        return switch (destinoNormalizado) {
            case "USUARIOS" -> new LinkedHashSet<>(usuarios);
            case "VISITANTES" -> new LinkedHashSet<>(visitantes);
            case "TODOS" -> {
                LinkedHashSet<String> correos = new LinkedHashSet<>(usuarios);
                correos.addAll(visitantes);
                yield correos;
            }
            default -> throw new RuntimeException("El grupo de destinatarios seleccionado no es valido.");
        };
    }

    private void validarConfiguracion() {
        if (!usaBrevoApi() && (mailHost == null || mailHost.isBlank())) {
            throw new RuntimeException("No se ha configurado el servidor SMTP. Completa los parametros spring.mail en application.properties.");
        }
        if (obtenerRemitente().isBlank()) {
            throw new RuntimeException("No se encontro un remitente configurado. Define app.mail.from o spring.mail.username.");
        }
    }

    private String obtenerRemitente() {
        if (mailFrom != null && !mailFrom.isBlank()) {
            return mailFrom.trim();
        }
        return mailUsername == null ? "" : mailUsername.trim();
    }

    private String obtenerNombreRemitente() {
        return (mailSenderName == null || mailSenderName.isBlank()) ? "Biometric Access" : mailSenderName.trim();
    }

    private boolean usaBrevoApi() {
        return brevoApiKey != null && !brevoApiKey.isBlank();
    }

    private String obtenerBrevoApiUrl() {
        return (brevoApiUrl == null || brevoApiUrl.isBlank())
                ? "https://api.brevo.com/v3/smtp/email"
                : brevoApiUrl.trim();
    }

    private byte[] generarQrPng(String contenido) {
        try {
            QRCodeWriter writer = new QRCodeWriter();
            BitMatrix matrix = writer.encode(contenido, BarcodeFormat.QR_CODE, 320, 320);
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(matrix, "PNG", outputStream);
            return outputStream.toByteArray();
        } catch (WriterException | IOException ex) {
            throw new RuntimeException("No fue posible generar la imagen del codigo QR. Detalle: " + ex.getMessage());
        }
    }

    private String limpiarNombreArchivo(String valor) {
        return valor.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-+|-+$", "");
    }
}
