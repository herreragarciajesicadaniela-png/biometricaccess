package com.example.biometricaccess.service;

import com.example.biometricaccess.model.Usuario;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;

@Service
public class CarnetGeneratorService {

    private static final Path ROOT_DIR = Path.of("").toAbsolutePath().normalize();
    private static final Path SCRIPT_PATH = ROOT_DIR.resolve(Path.of("python_modules", "carnet_generator", "main.py"));

    private final String pythonCommand;
    private final Path outputDir;

    public CarnetGeneratorService(@Value("${app.python.command:}") String pythonCommand,
                                  @Value("${app.storage.root:uploads}") String storageRoot) {
        this.pythonCommand = pythonCommand == null ? "" : pythonCommand.trim();
        this.outputDir = Path.of(storageRoot, "carnets").toAbsolutePath().normalize();
    }

    public Path generarCarnetPdf(Usuario usuario) {
        if (usuario == null || usuario.getId() == null) {
            throw new RuntimeException("No fue posible identificar el usuario para generar el carnet.");
        }
        if (!Files.exists(SCRIPT_PATH)) {
            throw new RuntimeException("No se encontro el modulo Python del generador de carnets.");
        }

        try {
            Files.createDirectories(outputDir);
        } catch (IOException ex) {
            throw new RuntimeException("No fue posible preparar la carpeta de salida de carnets.");
        }

        List<List<String>> candidates = buildPythonCandidates();
        StringBuilder attempts = new StringBuilder();

        for (List<String> candidate : candidates) {
            List<String> command = new ArrayList<>(candidate);
            command.add(SCRIPT_PATH.toString());
            command.add("--id");
            command.add(usuario.getId().toString());
            command.add("--output");
            command.add(outputDir.toString());

            ProcessBuilder builder = new ProcessBuilder(command);
            builder.directory(SCRIPT_PATH.getParent().toFile());
            builder.redirectErrorStream(true);

            try {
                Process process = builder.start();
                String output = readProcessOutput(process);
                int exitCode = process.waitFor();
                if (exitCode == 0) {
                    Path pdfPath = extractGeneratedPdfPath(output);
                    if (pdfPath == null) {
                        pdfPath = resolvePdfPath(usuario);
                    }
                    if (Files.exists(pdfPath)) {
                        return pdfPath;
                    }
                    throw new RuntimeException("El carnet fue generado, pero no se encontro el archivo PDF esperado.");
                }
                attempts.append(String.join(" ", candidate))
                        .append(": ")
                        .append(output.isBlank() ? "Proceso finalizo con error." : output)
                        .append(System.lineSeparator());
            } catch (IOException ex) {
                attempts.append(String.join(" ", candidate))
                        .append(": No se encontro el ejecutable.")
                        .append(System.lineSeparator());
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("La generacion del carnet fue interrumpida.");
            }
        }

        throw new RuntimeException(
                "No fue posible generar el carnet. Verifica que Python y las dependencias del modulo esten instaladas. "
                        + attempts.toString().trim()
        );
    }

    private List<List<String>> buildPythonCandidates() {
        List<List<String>> candidates = new ArrayList<>();
        if (!pythonCommand.isBlank()) {
            candidates.add(List.of(pythonCommand));
        }
        candidates.add(List.of("python"));
        candidates.add(List.of("py"));
        candidates.add(List.of("python3"));
        return candidates;
    }

    private String readProcessOutput(Process process) throws IOException {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
            StringBuilder output = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                if (!output.isEmpty()) {
                    output.append(System.lineSeparator());
                }
                output.append(line);
            }
            return output.toString();
        }
    }

    private Path resolvePdfPath(Usuario usuario) {
        String baseName = sanitizeFilename(
                usuario.getNumeroDocumento() + "_" + usuario.getNombres() + "_" + usuario.getApellidos()
        );
        return outputDir.resolve("carnet_" + baseName + ".pdf");
    }

    private Path extractGeneratedPdfPath(String output) {
        if (output == null || output.isBlank()) {
            return null;
        }

        for (String line : output.split("\\R")) {
            String trimmed = line.trim();
            if (trimmed.startsWith("PDF:")) {
                String pathText = trimmed.substring(4).trim();
                if (!pathText.isBlank()) {
                    return Path.of(pathText);
                }
            }
        }
        return null;
    }

    private String sanitizeFilename(String value) {
        String normalized = Normalizer.normalize(value == null ? "" : value, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        String clean = normalized
                .replaceAll("[^a-zA-Z0-9_-]+", "_")
                .replaceAll("_+", "_")
                .replaceAll("^_|_$", "");
        return clean.isBlank() ? "usuario" : clean;
    }
}

