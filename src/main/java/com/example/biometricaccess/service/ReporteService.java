package com.example.biometricaccess.service;

import com.example.biometricaccess.model.Equipo;
import com.example.biometricaccess.model.Ingreso;
import com.example.biometricaccess.model.Vehiculo;
import com.example.biometricaccess.model.Visitante;
import com.example.biometricaccess.repository.EquipoRepository;
import com.example.biometricaccess.repository.IngresoRepository;
import com.example.biometricaccess.repository.VehiculoRepository;
import com.example.biometricaccess.repository.VisitanteRepository;
import com.lowagie.text.Chunk;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ReporteService {

    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final IngresoRepository ingresoRepository;
    private final VisitanteRepository visitanteRepository;
    private final EquipoRepository equipoRepository;
    private final VehiculoRepository vehiculoRepository;

    public byte[] generarReporteIngresos(LocalDate fechaDesde,
                                         LocalDate fechaHasta,
                                         String tipoIngreso,
                                         String estadoIngreso,
                                         String identificadorVisitante) {
        LocalDateTime desde = fechaDesde == null ? null : fechaDesde.atStartOfDay();
        LocalDateTime hasta = fechaHasta == null ? null : fechaHasta.atTime(23, 59, 59);
        String tipoNormalizado = normalizarTexto(tipoIngreso);
        String estadoNormalizado = normalizarTexto(estadoIngreso);
        String identificadorNormalizado = normalizarTextoLibre(identificadorVisitante);

        List<Ingreso> ingresos = ingresoRepository.buscarParaReporte(
                desde,
                hasta,
                tipoNormalizado,
                estadoNormalizado,
                identificadorNormalizado
        );

        Map<String, String> filtros = new LinkedHashMap<>();
        filtros.put("Fecha desde", fechaDesde == null ? "Todas" : FECHA.format(fechaDesde));
        filtros.put("Fecha hasta", fechaHasta == null ? "Todas" : FECHA.format(fechaHasta));
        filtros.put("Tipo", tipoNormalizado == null ? "Todos" : tipoNormalizado);
        filtros.put("Estado", estadoNormalizado == null ? "Todos" : estadoNormalizado);
        filtros.put("Visitante", identificadorNormalizado == null ? "Todos" : identificadorNormalizado);
        filtros.put("Total registros", String.valueOf(ingresos.size()));

        return construirPdf("Reporte de ingresos", document -> {
            agregarResumenFiltros(document, filtros);

            PdfPTable table = new PdfPTable(new float[]{2.1f, 2.1f, 3.1f, 1.7f, 1.9f, 1.8f, 2.2f, 1.5f});
            table.setWidthPercentage(100);
            agregarCabeceras(table, "Ingreso", "Salida", "Visitante", "Documento", "Tipo", "Referencia", "Motivo", "Estado");

            if (ingresos.isEmpty()) {
                agregarFilaVacia(table, 8, "No se encontraron ingresos con los filtros seleccionados.");
            } else {
                for (Ingreso ingreso : ingresos) {
                    agregarCelda(table, FECHA_HORA.format(ingreso.getFechaHoraIngreso()));
                    agregarCelda(table, ingreso.getFechaHoraSalida() == null ? "-" : FECHA_HORA.format(ingreso.getFechaHoraSalida()));
                    agregarCelda(table, ingreso.getVisitante().getCodigoVisitante() + " - " + ingreso.getVisitante().getNombres() + " " + ingreso.getVisitante().getApellidos());
                    agregarCelda(table, ingreso.getVisitante().getNumeroDocumento());
                    agregarCelda(table, ingreso.getTipoIngreso());
                    agregarCelda(table, obtenerReferencia(ingreso));
                    agregarCelda(table, ingreso.getMotivoVisita() == null ? "-" : ingreso.getMotivoVisita());
                    agregarCelda(table, ingreso.getEstadoIngreso());
                }
            }

            document.add(table);
        });
    }

    public byte[] generarReportePersonal(LocalDate fechaDesde,
                                           LocalDate fechaHasta,
                                           String perfil,
                                           String estado) {
        LocalDateTime desde = fechaDesde == null ? null : fechaDesde.atStartOfDay();
        LocalDateTime hasta = fechaHasta == null ? null : fechaHasta.atTime(23, 59, 59);
        String perfilNormalizado = normalizarTexto(perfil);
        String estadoNormalizado = normalizarTexto(estado);

        List<Visitante> personal = visitanteRepository.buscarParaReporte(perfilNormalizado, estadoNormalizado, desde, hasta);

        Map<String, String> filtros = new LinkedHashMap<>();
        filtros.put("Fecha desde", fechaDesde == null ? "Todas" : FECHA.format(fechaDesde));
        filtros.put("Fecha hasta", fechaHasta == null ? "Todas" : FECHA.format(fechaHasta));
        filtros.put("Perfil", perfilNormalizado == null ? "Todos" : perfilNormalizado);
        filtros.put("Estado", estadoNormalizado == null ? "Todos" : estadoNormalizado);
        filtros.put("Total registros", String.valueOf(personal.size()));

        return construirPdf("Reporte de personal", document -> {
            agregarResumenFiltros(document, filtros);

            PdfPTable table = new PdfPTable(new float[]{1.8f, 1.6f, 2.8f, 1.7f, 2f, 1.7f, 2.2f, 1.4f});
            table.setWidthPercentage(100);
            agregarCabeceras(table, "Codigo", "Documento", "Nombre", "Perfil", "Telefono", "Correo", "Empresa/Entidad", "Estado");

            if (personal.isEmpty()) {
                agregarFilaVacia(table, 8, "No se encontro personal con los filtros seleccionados.");
            } else {
                for (Visitante visitante : personal) {
                    agregarCelda(table, visitante.getCodigoVisitante());
                    agregarCelda(table, visitante.getNumeroDocumento());
                    agregarCelda(table, visitante.getNombres() + " " + visitante.getApellidos());
                    agregarCelda(table, visitante.getPerfil());
                    agregarCelda(table, textoSeguro(visitante.getTelefono()));
                    agregarCelda(table, textoSeguro(visitante.getEmail()));
                    agregarCelda(table, textoSeguro(visitante.getEmpresaDependencia()));
                    agregarCelda(table, visitante.getEstado());
                }
            }

            document.add(table);
        });
    }

    public byte[] generarReporteEquipos(String tipoEquipo,
                                        String estado,
                                        String identificadorVisitante) {
        String tipoNormalizado = normalizarTexto(tipoEquipo);
        String estadoNormalizado = normalizarTexto(estado);
        String identificadorNormalizado = normalizarTextoLibre(identificadorVisitante);

        List<Equipo> equipos = equipoRepository.buscarParaReporte(tipoNormalizado, estadoNormalizado, identificadorNormalizado);

        Map<String, String> filtros = new LinkedHashMap<>();
        filtros.put("Tipo de equipo", tipoNormalizado == null ? "Todos" : tipoNormalizado);
        filtros.put("Estado", estadoNormalizado == null ? "Todos" : estadoNormalizado);
        filtros.put("Visitante", identificadorNormalizado == null ? "Todos" : identificadorNormalizado);
        filtros.put("Total registros", String.valueOf(equipos.size()));

        return construirPdf("Reporte de equipos", document -> {
            agregarResumenFiltros(document, filtros);

            PdfPTable table = new PdfPTable(new float[]{1.9f, 1.5f, 1.4f, 1.4f, 1.2f, 2.8f, 1.6f, 1.4f});
            table.setWidthPercentage(100);
            agregarCabeceras(table, "Serial", "Tipo", "Marca", "Modelo", "Color", "Visitante", "Documento", "Estado");

            if (equipos.isEmpty()) {
                agregarFilaVacia(table, 8, "No se encontraron equipos con los filtros seleccionados.");
            } else {
                for (Equipo equipo : equipos) {
                    agregarCelda(table, equipo.getSerial());
                    agregarCelda(table, equipo.getTipoEquipo());
                    agregarCelda(table, textoSeguro(equipo.getMarca()));
                    agregarCelda(table, textoSeguro(equipo.getModelo()));
                    agregarCelda(table, textoSeguro(equipo.getColor()));
                    agregarCelda(table, equipo.getVisitante().getCodigoVisitante() + " - " + equipo.getVisitante().getNombres() + " " + equipo.getVisitante().getApellidos());
                    agregarCelda(table, equipo.getVisitante().getNumeroDocumento());
                    agregarCelda(table, equipo.getEstado());
                }
            }

            document.add(table);
        });
    }

    public byte[] generarReporteVehiculos(String tipoVehiculo,
                                          String estado,
                                          String identificadorVisitante) {
        String tipoNormalizado = normalizarTexto(tipoVehiculo);
        String estadoNormalizado = normalizarTexto(estado);
        String identificadorNormalizado = normalizarTextoLibre(identificadorVisitante);

        List<Vehiculo> vehiculos = vehiculoRepository.buscarParaReporte(tipoNormalizado, estadoNormalizado, identificadorNormalizado);

        Map<String, String> filtros = new LinkedHashMap<>();
        filtros.put("Tipo de vehiculo", tipoNormalizado == null ? "Todos" : tipoNormalizado);
        filtros.put("Estado", estadoNormalizado == null ? "Todos" : estadoNormalizado);
        filtros.put("Visitante", identificadorNormalizado == null ? "Todos" : identificadorNormalizado);
        filtros.put("Total registros", String.valueOf(vehiculos.size()));

        return construirPdf("Reporte de vehiculos", document -> {
            agregarResumenFiltros(document, filtros);

            PdfPTable table = new PdfPTable(new float[]{1.7f, 1.5f, 1.4f, 1.4f, 1.2f, 2.8f, 1.6f, 1.4f});
            table.setWidthPercentage(100);
            agregarCabeceras(table, "Placa/Serial", "Tipo", "Marca", "Modelo", "Color", "Visitante", "Documento", "Estado");

            if (vehiculos.isEmpty()) {
                agregarFilaVacia(table, 8, "No se encontraron vehiculos con los filtros seleccionados.");
            } else {
                for (Vehiculo vehiculo : vehiculos) {
                    agregarCelda(table, vehiculo.getPlaca());
                    agregarCelda(table, vehiculo.getTipoVehiculo());
                    agregarCelda(table, textoSeguro(vehiculo.getMarca()));
                    agregarCelda(table, textoSeguro(vehiculo.getModelo()));
                    agregarCelda(table, textoSeguro(vehiculo.getColor()));
                    agregarCelda(table, vehiculo.getVisitante().getCodigoVisitante() + " - " + vehiculo.getVisitante().getNombres() + " " + vehiculo.getVisitante().getApellidos());
                    agregarCelda(table, vehiculo.getVisitante().getNumeroDocumento());
                    agregarCelda(table, vehiculo.getEstado());
                }
            }

            document.add(table);
        });
    }

    public byte[] generarReporteEstadisticoGeneral() {
        Map<String, String> resumenGeneral = new LinkedHashMap<>();
        resumenGeneral.put("Personal activos", String.valueOf(visitanteRepository.countByEstado("ACTIVO")));
        resumenGeneral.put("Personal inactivos", String.valueOf(visitanteRepository.countByEstado("INACTIVO")));
        resumenGeneral.put("Equipos activos", String.valueOf(equipoRepository.countByEstado("ACTIVO")));
        resumenGeneral.put("Equipos inactivos", String.valueOf(equipoRepository.countByEstado("INACTIVO")));
        resumenGeneral.put("Vehiculos activos", String.valueOf(vehiculoRepository.countByEstado("ACTIVO")));
        resumenGeneral.put("Vehiculos inactivos", String.valueOf(vehiculoRepository.countByEstado("INACTIVO")));

        return construirPdf("Reporte estadistico general", document -> {
            agregarResumenFiltros(document, resumenGeneral);

            document.add(new Paragraph("Personal por perfil", subtituloFont()));
            document.add(crearTablaResumen("Perfil", "Cantidad", visitanteRepository.contarPorPerfil()));
            document.add(Chunk.NEWLINE);

            document.add(new Paragraph("Ingresos por tipo", subtituloFont()));
            document.add(crearTablaResumen("Tipo de ingreso", "Cantidad", ingresoRepository.contarPorTipoIngreso()));
            document.add(Chunk.NEWLINE);

            document.add(new Paragraph("Ingresos por estado", subtituloFont()));
            document.add(crearTablaResumen("Estado", "Cantidad", ingresoRepository.contarPorEstadoIngreso()));
            document.add(Chunk.NEWLINE);

            document.add(new Paragraph("Equipos por tipo", subtituloFont()));
            document.add(crearTablaResumen("Tipo de equipo", "Cantidad", equipoRepository.contarPorTipoEquipo()));
            document.add(Chunk.NEWLINE);

            document.add(new Paragraph("Vehiculos por tipo", subtituloFont()));
            document.add(crearTablaResumen("Tipo de vehiculo", "Cantidad", vehiculoRepository.contarPorTipoVehiculo()));
        });
    }

    private byte[] construirPdf(String titulo, PdfContentWriter writer) {
        try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4.rotate(), 28, 28, 32, 30);
            PdfWriter.getInstance(document, output);
            document.open();

            agregarEncabezadoInstitucional(document, titulo);
            writer.write(document);
            agregarBloqueFirma(document);
            document.close();
            return output.toByteArray();
        } catch (Exception ex) {
            throw new RuntimeException("No fue posible generar el reporte PDF.", ex);
        }
    }

    private void agregarEncabezadoInstitucional(Document document, String titulo) throws Exception {
        PdfPTable encabezado = new PdfPTable(new float[]{1.2f, 4.8f});
        encabezado.setWidthPercentage(100);
        encabezado.setSpacingAfter(10f);

        PdfPCell logoCell = new PdfPCell();
        logoCell.setBorder(Rectangle.NO_BORDER);
        logoCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        try {
            Image logo = Image.getInstance(new ClassPathResource("static/img/logo.png").getURL());
            logo.scaleToFit(70, 70);
            logoCell.addElement(logo);
        } catch (Exception ex) {
            logoCell.addElement(new Phrase("Biometric Access", cabeceraFont()));
        }
        encabezado.addCell(logoCell);

        PdfPCell textoCell = new PdfPCell();
        textoCell.setBorder(Rectangle.NO_BORDER);
        textoCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        textoCell.addElement(new Paragraph("Biometric Access", tituloFont()));
        textoCell.addElement(new Paragraph("Sistema de control de acceso - SENA", subtituloFont()));
        textoCell.addElement(new Paragraph(titulo, subtituloFont()));
        textoCell.addElement(new Paragraph("Generado el " + FECHA_HORA.format(LocalDateTime.now()), textoFont()));
        encabezado.addCell(textoCell);

        document.add(encabezado);
    }

    private void agregarBloqueFirma(Document document) throws DocumentException {
        document.add(Chunk.NEWLINE);
        document.add(Chunk.NEWLINE);

        PdfPTable firma = new PdfPTable(new float[]{1f, 1f});
        firma.setWidthPercentage(100);

        PdfPCell elaboro = new PdfPCell();
        elaboro.setBorder(Rectangle.NO_BORDER);
        elaboro.addElement(new Paragraph("_______________________________", textoFont()));
        elaboro.addElement(new Paragraph("Elaborado por", cabeceraFont()));
        elaboro.addElement(new Paragraph("Biometric Access", textoFont()));
        firma.addCell(elaboro);

        PdfPCell reviso = new PdfPCell();
        reviso.setBorder(Rectangle.NO_BORDER);
        reviso.addElement(new Paragraph("_______________________________", textoFont()));
        reviso.addElement(new Paragraph("Revisado por", cabeceraFont()));
        reviso.addElement(new Paragraph("Coordinacion / Administracion", textoFont()));
        firma.addCell(reviso);

        document.add(firma);
    }

    private void agregarResumenFiltros(Document document, Map<String, String> valores) throws DocumentException {
        PdfPTable resumen = new PdfPTable(new float[]{2.2f, 4.8f});
        resumen.setWidthPercentage(100);
        resumen.setSpacingAfter(14f);

        for (Map.Entry<String, String> entry : valores.entrySet()) {
            PdfPCell etiqueta = new PdfPCell(new Phrase(entry.getKey(), cabeceraFont()));
            etiqueta.setPadding(7f);
            etiqueta.setBackgroundColor(new java.awt.Color(240, 245, 251));
            resumen.addCell(etiqueta);

            PdfPCell valor = new PdfPCell(new Phrase(entry.getValue(), textoFont()));
            valor.setPadding(7f);
            resumen.addCell(valor);
        }

        document.add(resumen);
    }

    private PdfPTable crearTablaResumen(String primeraColumna, String segundaColumna, List<Object[]> filas) {
        PdfPTable table = new PdfPTable(new float[]{4f, 1.5f});
        table.setWidthPercentage(100);
        agregarCabeceras(table, primeraColumna, segundaColumna);

        if (filas.isEmpty()) {
            agregarFilaVacia(table, 2, "Sin informacion disponible.");
            return table;
        }

        for (Object[] fila : filas) {
            agregarCelda(table, fila[0] == null ? "-" : String.valueOf(fila[0]));
            agregarCelda(table, String.valueOf(fila[1]));
        }

        return table;
    }

    private void agregarCabeceras(PdfPTable table, String... titulos) {
        for (String titulo : titulos) {
            PdfPCell header = new PdfPCell(new Phrase(titulo, cabeceraFont()));
            header.setPadding(8f);
            header.setBackgroundColor(new java.awt.Color(226, 235, 247));
            table.addCell(header);
        }
    }

    private void agregarCelda(PdfPTable table, String valor) {
        PdfPCell cell = new PdfPCell(new Phrase(valor, textoFont()));
        cell.setPadding(7f);
        table.addCell(cell);
    }

    private void agregarFilaVacia(PdfPTable table, int columnas, String mensaje) {
        PdfPCell empty = new PdfPCell(new Phrase(mensaje, textoFont()));
        empty.setColspan(columnas);
        empty.setPadding(9f);
        empty.setHorizontalAlignment(Element.ALIGN_CENTER);
        table.addCell(empty);
    }

    private String obtenerReferencia(Ingreso ingreso) {
        if (ingreso.getEquipo() != null) {
            return ingreso.getEquipo().getSerial();
        }
        if (ingreso.getVehiculo() != null) {
            return ingreso.getVehiculo().getPlaca();
        }
        return "-";
    }

    private String textoSeguro(String valor) {
        return valor == null || valor.isBlank() ? "-" : valor;
    }

    private String normalizarTexto(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim().toUpperCase();
    }

    private String normalizarTextoLibre(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }

    private Font tituloFont() {
        return FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
    }

    private Font subtituloFont() {
        return FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11);
    }

    private Font cabeceraFont() {
        return FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);
    }

    private Font textoFont() {
        return FontFactory.getFont(FontFactory.HELVETICA, 9);
    }

    @FunctionalInterface
    private interface PdfContentWriter {
        void write(Document document) throws DocumentException;
    }
}




