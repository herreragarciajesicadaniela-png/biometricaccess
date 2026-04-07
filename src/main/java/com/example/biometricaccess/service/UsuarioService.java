package com.example.biometricaccess.service;

import com.example.biometricaccess.model.Usuario;
import com.example.biometricaccess.repository.RolRepository;
import com.example.biometricaccess.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.text.Normalizer;
import java.time.LocalDateTime;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service
public class UsuarioService {
    private static final String ALFABETO_TEMPORAL = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private static final Set<String> ROLES_PERMITIDOS = Set.of(
            "ADMINISTRADOR",
            "COORDINADOR",
            "GUARDA_SEGURIDAD"
    );

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;
    private final CorreoMasivoService correoMasivoService;
    private final Path directorioFotos;

    public UsuarioService(UsuarioRepository usuarioRepository,
                          RolRepository rolRepository,
                          PasswordEncoder passwordEncoder,
                          CorreoMasivoService correoMasivoService,
                          @Value("${app.storage.root:uploads}") String storageRoot) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
        this.correoMasivoService = correoMasivoService;
        this.directorioFotos = Path.of(storageRoot, "usuarios").toAbsolutePath().normalize();
    }

    public Usuario obtenerPorUsername(String username) {
        return usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con nombre de usuario: " + username));
    }

    public List<Usuario> listar() {
        return usuarioRepository.findAll().stream()
                .sorted(Comparator
                        .comparing((Usuario u) -> "INACTIVO".equalsIgnoreCase(u.getEstado()) ? 1 : 0)
                        .thenComparing(Usuario::getFechaCreacion, Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    public List<Usuario> buscar(String filtro) {
        if (filtro == null || filtro.isBlank()) {
            return listar();
        }
        return usuarioRepository.buscarPorFiltro(filtro.trim());
    }

    public Usuario obtenerPorId(Integer idUsuario) {
        return usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado."));
    }

    public record RegistroUsuarioResultado(Usuario usuario, String claveTemporal) {}
    public record RecuperacionPasswordResultado(Usuario usuario, String claveTemporal) {}

    @Transactional
    public RegistroUsuarioResultado registrarUsuarioYEnviarCredenciales(String nombreRol,
                                                                        String tipoDocumento,
                                                                        String numeroDocumento,
                                                                        String nombres,
                                                                        String apellidos,
                                                                        String email,
                                                                        String telefono,
                                                                        MultipartFile fotoArchivo,
                                                                        String fotoCapturadaBase64) {
        RegistroUsuarioResultado resultado = registrarUsuario(
                nombreRol, tipoDocumento, numeroDocumento, nombres, apellidos, email, telefono, fotoArchivo, fotoCapturadaBase64
        );

        Usuario usuario = resultado.usuario();
        correoMasivoService.enviarCredencialesAcceso(
                usuario.getEmail(),
                usuario.getNombres() + " " + usuario.getApellidos(),
                usuario.getUsername(),
                resultado.claveTemporal()
        );

        return resultado;
    }

    public RegistroUsuarioResultado registrarUsuario(String nombreRol,
                                                     String tipoDocumento,
                                                     String numeroDocumento,
                                                     String nombres,
                                                     String apellidos,
                                                     String email,
                                                     String telefono,
                                                     MultipartFile fotoArchivo,
                                                     String fotoCapturadaBase64) {

        String rolNormalizado = nombreRol == null ? "" : nombreRol.trim().toUpperCase();
        if (!ROLES_PERMITIDOS.contains(rolNormalizado)) {
            throw new RuntimeException("El rol seleccionado no es valido.");
        }

        String emailNormalizado = normalizarEmail(email);

        if (usuarioRepository.findByNumeroDocumento(numeroDocumento.trim()).isPresent()) {
            throw new RuntimeException("Ya existe un usuario registrado con ese numero de documento.");
        }
        if (usuarioRepository.findByEmail(emailNormalizado).isPresent()) {
            throw new RuntimeException("Ya existe un usuario registrado con ese correo electronico.");
        }

        var rol = rolRepository.findByNombre(rolNormalizado)
                .orElseThrow(() -> new RuntimeException("No existe el rol seleccionado en la base de datos."));

        String usernameGenerado = generarUsername(nombres, apellidos);
        String claveTemporal = generarClaveTemporal();
        String fotoUrl = guardarFotoUsuario(numeroDocumento, fotoArchivo, fotoCapturadaBase64, null);

        Usuario usuario = Usuario.builder()
                .rol(rol)
                .tipoDocumento(tipoDocumento.trim().toUpperCase())
                .numeroDocumento(numeroDocumento.trim())
                .nombres(nombres.trim())
                .apellidos(apellidos.trim())
                .email(emailNormalizado)
                .username(usernameGenerado)
                .telefono(telefono == null ? null : telefono.trim())
                .fotoUrl(fotoUrl)
                .passwordHash(passwordEncoder.encode(claveTemporal))
                .debeCambiarPassword(true)
                .estado("ACTIVO")
                .fechaCreacion(LocalDateTime.now())
                .fechaActualizacion(LocalDateTime.now())
                .build();

        return new RegistroUsuarioResultado(usuarioRepository.save(usuario), claveTemporal);
    }

    public Usuario actualizarUsuario(Integer idUsuario,
                                     String nombreRol,
                                     String tipoDocumento,
                                     String numeroDocumento,
                                     String nombres,
                                     String apellidos,
                                     String email,
                                     String telefono,
                                     String estado,
                                     String password,
                                     MultipartFile fotoArchivo,
                                     String fotoCapturadaBase64) {

        Usuario usuario = obtenerPorId(idUsuario);
        String rolNormalizado = nombreRol == null ? "" : nombreRol.trim().toUpperCase();
        if (!ROLES_PERMITIDOS.contains(rolNormalizado)) {
            throw new RuntimeException("El rol seleccionado no es valido.");
        }

        usuarioRepository.findByNumeroDocumento(numeroDocumento.trim())
                .filter(existente -> !existente.getId().equals(idUsuario))
                .ifPresent(existente -> {
                    throw new RuntimeException("Ya existe otro usuario con ese numero de documento.");
                });

        String emailNormalizado = normalizarEmail(email);
        usuarioRepository.findByEmail(emailNormalizado)
                .filter(existente -> !existente.getId().equals(idUsuario))
                .ifPresent(existente -> {
                    throw new RuntimeException("Ya existe otro usuario con ese correo electronico.");
                });

        var rol = rolRepository.findByNombre(rolNormalizado)
                .orElseThrow(() -> new RuntimeException("No existe el rol seleccionado en la base de datos."));

        usuario.setRol(rol);
        usuario.setTipoDocumento(tipoDocumento.trim().toUpperCase());
        usuario.setNumeroDocumento(numeroDocumento.trim());
        usuario.setNombres(nombres.trim());
        usuario.setApellidos(apellidos.trim());
        usuario.setEmail(emailNormalizado);
        usuario.setUsername(generarUsername(nombres, apellidos, idUsuario));
        usuario.setTelefono(telefono == null ? null : telefono.trim());
        usuario.setEstado((estado == null || estado.isBlank()) ? "ACTIVO" : estado.trim().toUpperCase());
        usuario.setFotoUrl(guardarFotoUsuario(numeroDocumento, fotoArchivo, fotoCapturadaBase64, usuario.getFotoUrl()));
        usuario.setFechaActualizacion(LocalDateTime.now());

        if (password != null && !password.isBlank()) {
            usuario.setPasswordHash(passwordEncoder.encode(password));
            usuario.setDebeCambiarPassword(false);
        }

        return usuarioRepository.save(usuario);
    }

    public Usuario actualizarPerfilPropio(String usernameActual,
                                          String nombres,
                                          String apellidos,
                                          String telefono,
                                          String password,
                                          MultipartFile fotoArchivo,
                                          String fotoCapturadaBase64) {
        Usuario usuario = obtenerPorUsername(usernameActual);

        usuario.setNombres(nombres.trim());
        usuario.setApellidos(apellidos.trim());
        usuario.setUsername(generarUsername(nombres, apellidos, usuario.getId()));
        usuario.setTelefono(telefono == null ? null : telefono.trim());
        usuario.setFotoUrl(guardarFotoUsuario(usuario.getNumeroDocumento(), fotoArchivo, fotoCapturadaBase64, usuario.getFotoUrl()));
        usuario.setFechaActualizacion(LocalDateTime.now());

        if (password != null && !password.isBlank()) {
            usuario.setPasswordHash(passwordEncoder.encode(password));
            usuario.setDebeCambiarPassword(false);
        }

        return usuarioRepository.save(usuario);
    }

    public void cambiarPasswordPrimerIngreso(String usernameActual, String nuevaPassword) {
        if (nuevaPassword == null || nuevaPassword.isBlank()) {
            throw new RuntimeException("Debes ingresar una nueva contrasena.");
        }
        if (nuevaPassword.trim().length() < 6) {
            throw new RuntimeException("La nueva contrasena debe tener al menos 6 caracteres.");
        }

        Usuario usuario = obtenerPorUsername(usernameActual);
        usuario.setPasswordHash(passwordEncoder.encode(nuevaPassword.trim()));
        usuario.setDebeCambiarPassword(false);
        usuario.setFechaActualizacion(LocalDateTime.now());
        usuarioRepository.save(usuario);
    }

    public RecuperacionPasswordResultado generarNuevaClaveTemporalPorAcceso(String acceso) {
        String accesoNormalizado = acceso == null ? "" : acceso.trim().toLowerCase(Locale.ROOT);
        if (accesoNormalizado.isBlank()) {
            throw new RuntimeException("Debes ingresar tu usuario o correo para recuperar la contrasena.");
        }

        Usuario usuario = usuarioRepository.findByUsernameIgnoreCaseOrEmailIgnoreCase(accesoNormalizado, accesoNormalizado)
                .orElseThrow(() -> new RuntimeException("No se encontro un usuario asociado al dato ingresado."));

        if (!"ACTIVO".equalsIgnoreCase(usuario.getEstado())) {
            throw new RuntimeException("El usuario se encuentra inactivo y no puede recuperar acceso por este medio.");
        }

        String claveTemporal = generarClaveTemporal();
        usuario.setPasswordHash(passwordEncoder.encode(claveTemporal));
        usuario.setDebeCambiarPassword(true);
        usuario.setFechaActualizacion(LocalDateTime.now());
        return new RecuperacionPasswordResultado(usuarioRepository.save(usuario), claveTemporal);
    }

    @Transactional
    public void generarNuevaClaveTemporalYEnviarRecuperacion(String acceso) {
        RecuperacionPasswordResultado resultado = generarNuevaClaveTemporalPorAcceso(acceso);
        Usuario usuario = resultado.usuario();
        correoMasivoService.enviarRecuperacionPassword(
                usuario.getEmail(),
                usuario.getNombres() + " " + usuario.getApellidos(),
                usuario.getUsername(),
                resultado.claveTemporal()
        );
    }

    public void inhabilitarUsuario(Integer idUsuario, String usernameActual) {
        Usuario usuario = obtenerPorId(idUsuario);
        if (usuario.getUsername().equalsIgnoreCase(usernameActual)) {
            throw new RuntimeException("No puedes inhabilitar tu propio usuario mientras estas autenticado.");
        }

        usuario.setEstado("INACTIVO");
        usuario.setFechaActualizacion(LocalDateTime.now());
        usuarioRepository.save(usuario);
    }

    public String obtenerUsernameGeneradoPreview(String nombres, String apellidos) {
        return generarUsername(nombres, apellidos);
    }

    private String guardarFotoUsuario(String numeroDocumento,
                                      MultipartFile fotoArchivo,
                                      String fotoCapturadaBase64,
                                      String fotoActual) {
        try {
            Files.createDirectories(directorioFotos);

            if (fotoCapturadaBase64 != null && !fotoCapturadaBase64.isBlank()) {
                byte[] contenido = decodificarFotoBase64(fotoCapturadaBase64);
                String nombreArchivo = construirNombreArchivo(numeroDocumento, "png");
                Path destino = directorioFotos.resolve(nombreArchivo);
                Files.write(destino, contenido);
                return "/uploads/usuarios/" + nombreArchivo;
            }

            if (fotoArchivo != null && !fotoArchivo.isEmpty()) {
                String extension = obtenerExtension(fotoArchivo.getOriginalFilename());
                String nombreArchivo = construirNombreArchivo(numeroDocumento, extension);
                Path destino = directorioFotos.resolve(nombreArchivo);
                Files.copy(fotoArchivo.getInputStream(), destino, StandardCopyOption.REPLACE_EXISTING);
                return "/uploads/usuarios/" + nombreArchivo;
            }

            return fotoActual;
        } catch (IOException ex) {
            throw new RuntimeException("No fue posible guardar la foto del usuario.");
        }
    }

    private byte[] decodificarFotoBase64(String valor) {
        String limpio = valor;
        int separador = valor.indexOf(',');
        if (separador >= 0) {
            limpio = valor.substring(separador + 1);
        }
        return Base64.getDecoder().decode(limpio);
    }

    private String construirNombreArchivo(String numeroDocumento, String extension) {
        String base = (numeroDocumento == null || numeroDocumento.isBlank() ? "usuario" : numeroDocumento.trim()) + "-" + UUID.randomUUID();
        return base + "." + extension;
    }

    private String obtenerExtension(String nombreArchivo) {
        String extension = StringUtils.getFilenameExtension(nombreArchivo);
        if (extension == null || extension.isBlank()) {
            return "png";
        }
        return extension.toLowerCase(Locale.ROOT);
    }

    private String generarUsername(String nombres, String apellidos) {
        return generarUsername(nombres, apellidos, null);
    }

    private String generarUsername(String nombres, String apellidos, Integer idActual) {
        String primerNombre = primeraPalabra(nombres);
        String primerApellido = primeraPalabra(apellidos);

        String base = limpiarTexto(primerNombre) + "." + limpiarTexto(primerApellido);
        base = base.replaceAll("\\.+", ".").replaceAll("^\\.|\\.$", "");

        if (base.isBlank()) {
            throw new RuntimeException("No fue posible generar el nombre de usuario con los nombres y apellidos ingresados.");
        }

        Optional<Usuario> existenteBase = usuarioRepository.findByUsername(base);
        if (existenteBase.isEmpty() || (idActual != null && existenteBase.get().getId().equals(idActual))) {
            return base;
        }

        long consecutivo = usuarioRepository.countByUsernameStartingWith(base);
        String usernameAlterno = base + (consecutivo + 1);

        while (true) {
            Optional<Usuario> existente = usuarioRepository.findByUsername(usernameAlterno);
            if (existente.isEmpty() || (idActual != null && existente.get().getId().equals(idActual))) {
                return usernameAlterno;
            }
            consecutivo++;
            usernameAlterno = base + (consecutivo + 1);
        }
    }

    private String primeraPalabra(String valor) {
        return valor == null ? "" : valor.trim().split("\\s+")[0];
    }

    private String limpiarTexto(String valor) {
        String normalizado = Normalizer.normalize(valor == null ? "" : valor, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return normalizado
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]", "");
    }

    private String normalizarEmail(String email) {
        String emailNormalizado = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
        if (emailNormalizado.isBlank()) {
            throw new RuntimeException("Debes ingresar el correo electronico del usuario.");
        }
        if (!emailNormalizado.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new RuntimeException("Debes ingresar un correo electronico valido.");
        }
        return emailNormalizado;
    }

    private String generarClaveTemporal() {
        StringBuilder clave = new StringBuilder("Tmp-");
        for (int i = 0; i < 8; i++) {
            clave.append(ALFABETO_TEMPORAL.charAt(RANDOM.nextInt(ALFABETO_TEMPORAL.length())));
        }
        return clave.toString();
    }
}


