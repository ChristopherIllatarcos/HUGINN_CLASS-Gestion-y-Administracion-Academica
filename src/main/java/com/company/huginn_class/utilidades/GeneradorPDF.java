package com.company.huginn_class.utilidades;

import com.company.huginn_class.modelo.Alumno;
import com.company.huginn_class.modelo.Nota;
import com.company.huginn_class.modelo.Observacion;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.awt.Color;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class GeneradorPDF {

    private static final DateTimeFormatter FMT_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private GeneradorPDF() {
    }

    public static void exportarFichaAlumno(
            File destino,
            Alumno alumno,
            double porcentajeAsistencia,
            List<Nota> notas,
            List<Observacion> observaciones
    ) throws IOException, DocumentException {

        Document document = new Document(PageSize.LETTER, 36, 36, 40, 36);

        try (FileOutputStream fos = new FileOutputStream(destino)) {
            PdfWriter.getInstance(document, fos);
            document.open();

            Font fontTitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, new Color(30, 41, 59));
            Font fontSubtitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, new Color(51, 65, 85));
            Font fontNormal = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.DARK_GRAY);
            Font fontHeaderTabla = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.WHITE);
            Font fontCelda = FontFactory.getFont(FontFactory.HELVETICA, 9, Color.BLACK);

            // Encabezado
            Paragraph titulo = new Paragraph("HUGINN CLASS - FICHA INTEGRAL DEL ALUMNO", fontTitulo);
            titulo.setSpacingAfter(4);
            document.add(titulo);

            Paragraph fechaEmision = new Paragraph(
                    "Fecha de emisión: " + LocalDate.now().format(FMT_FECHA), fontNormal);
            fechaEmision.setSpacingAfter(14);
            document.add(fechaEmision);

            // Datos del alumno
            PdfPTable tablaDatos = new PdfPTable(2);
            tablaDatos.setWidthPercentage(100);
            tablaDatos.setSpacingAfter(14);
            tablaDatos.setWidths(new float[]{1.2f, 2.8f});

            agregarFilaDato(tablaDatos, "Nombre Completo:", alumno.getNombreCompleto(), fontSubtitulo, fontNormal);
            agregarFilaDato(tablaDatos, "RUT:", alumno.getRut(), fontSubtitulo, fontNormal);
            agregarFilaDato(tablaDatos, "Curso:", alumno.getCurso(), fontSubtitulo, fontNormal);
            agregarFilaDato(tablaDatos, "Estado:", alumno.getEstado(), fontSubtitulo, fontNormal);
            agregarFilaDato(tablaDatos, "Teléfono Apoderado:",
                    valorSeguro(alumno.getTelefonoApoderado()), fontSubtitulo, fontNormal);
            agregarFilaDato(tablaDatos, "Correo Apoderado:",
                    valorSeguro(alumno.getCorreoApoderado()), fontSubtitulo, fontNormal);
            agregarFilaDato(tablaDatos, "Asistencia Acumulada:",
                    String.format(Locale.US, "%.1f%%", porcentajeAsistencia), fontSubtitulo, fontNormal);

            document.add(tablaDatos);

            // Sección Calificaciones
            Paragraph secNotas = new Paragraph("Registro de Calificaciones (Escala 1.0 - 7.0)", fontSubtitulo);
            secNotas.setSpacingAfter(6);
            document.add(secNotas);

            PdfPTable tablaNotas = new PdfPTable(5);
            tablaNotas.setWidthPercentage(100);
            tablaNotas.setSpacingAfter(14);
            tablaNotas.setWidths(new float[]{2.2f, 2.5f, 1.0f, 1.1f, 1.3f});

            String[] headersNotas = {"Asignatura", "Evaluación", "Nota", "Pond. %", "Fecha"};
            for (String h : headersNotas) {
                tablaNotas.addCell(crearCeldaHeader(h, fontHeaderTabla));
            }

            if (notas == null || notas.isEmpty()) {
                PdfPCell vacia = new PdfPCell(new Phrase("Sin calificaciones registradas.", fontCelda));
                vacia.setColspan(5);
                vacia.setPadding(6);
                tablaNotas.addCell(vacia);
            } else {
                for (Nota n : notas) {
                    tablaNotas.addCell(crearCelda(n.getAsignatura(), fontCelda, Element.ALIGN_LEFT));
                    tablaNotas.addCell(crearCelda(n.getEvaluacion(), fontCelda, Element.ALIGN_LEFT));
                    tablaNotas.addCell(crearCelda(
                            String.format(Locale.US, "%.1f", n.getCalificacion()), fontCelda, Element.ALIGN_CENTER));
                    tablaNotas.addCell(crearCelda(
                            String.format(Locale.US, "%.0f%%", n.getPonderacion()), fontCelda, Element.ALIGN_CENTER));
                    String fStr = n.getFecha() != null ? n.getFecha().format(FMT_FECHA) : "-";
                    tablaNotas.addCell(crearCelda(fStr, fontCelda, Element.ALIGN_CENTER));
                }
            }
            document.add(tablaNotas);

            // Sección Observaciones
            Paragraph secObs = new Paragraph("Bitácora de Observaciones", fontSubtitulo);
            secObs.setSpacingAfter(6);
            document.add(secObs);

            PdfPTable tablaObs = new PdfPTable(4);
            tablaObs.setWidthPercentage(100);
            tablaObs.setWidths(new float[]{1.2f, 1.4f, 1.6f, 3.8f});

            String[] headersObs = {"Fecha", "Categoría", "Docente / Autor", "Detalle"};
            for (String h : headersObs) {
                tablaObs.addCell(crearCeldaHeader(h, fontHeaderTabla));
            }

            if (observaciones == null || observaciones.isEmpty()) {
                PdfPCell vacia = new PdfPCell(new Phrase("Sin observaciones registradas.", fontCelda));
                vacia.setColspan(4);
                vacia.setPadding(6);
                tablaObs.addCell(vacia);
            } else {
                for (Observacion o : observaciones) {
                    String fStr = o.getFecha() != null ? o.getFecha().format(FMT_FECHA) : "-";
                    tablaObs.addCell(crearCelda(fStr, fontCelda, Element.ALIGN_CENTER));
                    tablaObs.addCell(crearCelda(o.getCategoria(), fontCelda, Element.ALIGN_CENTER));
                    tablaObs.addCell(crearCelda(o.getAutor(), fontCelda, Element.ALIGN_LEFT));
                    tablaObs.addCell(crearCelda(o.getDetalle(), fontCelda, Element.ALIGN_LEFT));
                }
            }
            document.add(tablaObs);

            document.close();
        }
    }

    private static void agregarFilaDato(PdfPTable tabla, String etiqueta, String valor, Font fEtiq, Font fVal) {
        PdfPCell c1 = new PdfPCell(new Phrase(etiqueta, fEtiq));
        c1.setPadding(5);
        c1.setBackgroundColor(new Color(241, 245, 249));
        c1.setBorderColor(new Color(203, 213, 225));

        PdfPCell c2 = new PdfPCell(new Phrase(valor, fVal));
        c2.setPadding(5);
        c2.setBorderColor(new Color(203, 213, 225));

        tabla.addCell(c1);
        tabla.addCell(c2);
    }

    private static PdfPCell crearCeldaHeader(String texto, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(texto, font));
        cell.setBackgroundColor(new Color(30, 41, 59));
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setPadding(6);
        return cell;
    }

    private static PdfPCell crearCelda(String texto, Font font, int alineacion) {
        PdfPCell cell = new PdfPCell(new Phrase(texto != null ? texto : "-", font));
        cell.setHorizontalAlignment(alineacion);
        cell.setPadding(5);
        cell.setBorderColor(new Color(203, 213, 225));
        return cell;
    }

    private static String valorSeguro(String s) {
        return (s == null || s.isBlank()) ? "No registrado" : s.trim();
    }
}