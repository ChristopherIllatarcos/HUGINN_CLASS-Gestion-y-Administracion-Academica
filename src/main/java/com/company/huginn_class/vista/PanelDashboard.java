package com.company.huginn_class.vista;

import com.company.huginn_class.dao.AlumnoDAO;
import com.company.huginn_class.dao.AsistenciaDAO;
import com.company.huginn_class.dao.NotaDAO;
import com.company.huginn_class.dao.ObservacionDAO;
import com.company.huginn_class.modelo.Alumno;
import com.company.huginn_class.modelo.Asistencia;
import com.company.huginn_class.modelo.Nota;
import com.company.huginn_class.modelo.Observacion;
import com.company.huginn_class.utilidades.AlertaUtil;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class PanelDashboard {

    private static class RegistroAlumnoDashboard {

        final Alumno alumno;
        final boolean sinAsistencia;
        final double porcentajeAsistencia;
        final boolean tieneNotas;
        final double promedioPonderado;
        final int cantidadNotas;
        final int observacionesAbiertas;
        final int severidad; // 1 = Crítico, 2 = Preventivo, 3 = Estable
        final String estadoTexto;
        final String diagnosticoCorto;

        RegistroAlumnoDashboard(Alumno alumno, boolean sinAsistencia, double porcentajeAsistencia,
                boolean tieneNotas, double promedioPonderado, int cantidadNotas,
                int observacionesAbiertas, int severidad, String estadoTexto, String diagnosticoCorto) {
            this.alumno = alumno;
            this.sinAsistencia = sinAsistencia;
            this.porcentajeAsistencia = porcentajeAsistencia;
            this.tieneNotas = tieneNotas;
            this.promedioPonderado = promedioPonderado;
            this.cantidadNotas = cantidadNotas;
            this.observacionesAbiertas = observacionesAbiertas;
            this.severidad = severidad;
            this.estadoTexto = estadoTexto;
            this.diagnosticoCorto = diagnosticoCorto;
        }
    }

    private final AlumnoDAO alumnoDAO = new AlumnoDAO();
    private final AsistenciaDAO asistenciaDAO = new AsistenciaDAO();
    private final NotaDAO notaDAO = new NotaDAO();
    private final ObservacionDAO observacionDAO = new ObservacionDAO();

    private final Consumer<String> onNavegarModulo;
    private final List<RegistroAlumnoDashboard> todosLosRegistros = new ArrayList<>();

    private ComboBox<String> cmbCurso;
    private ComboBox<String> cmbFiltroEstado;
    private TextField txtBuscar;

    private Label lblKpiPromedio;
    private Label lblKpiAsistencia;
    private Label lblKpiCriticos;
    private Label lblKpiObs;
    private Label lblContadorLista;

    private VBox contenedorFilasAlumnos;
    private VBox filaSeleccionadaVisual;
    private RegistroAlumnoDashboard seleccionado;

    private Label lblDetalleNombre;
    private Label lblDetalleSub;
    private Label lblDetalleBadge;
    private Label lblDetallePromedio;
    private ProgressBar pbDetallePromedio;
    private Label lblDetalleAsistencia;
    private ProgressBar pbDetalleAsistencia;
    private Label lblDetalleObs;
    private Label lblDetalleRecomendacion;

    public PanelDashboard() {
        this(null);
    }

    public PanelDashboard(Consumer<String> onNavegarModulo) {
        this.onNavegarModulo = onNavegarModulo;
    }

    public ScrollPane getRoot() {
        VBox root = new VBox(14);
        root.setPadding(new Insets(4));

        HBox barraFiltros = crearBarraFiltros();
        HBox filaMetricas = crearFilaMetricas();

        HBox zonaTrabajo = new HBox(16);
        VBox.setVgrow(zonaTrabajo, Priority.ALWAYS);

        VBox panelLista = crearPanelListaAlumnos();
        HBox.setHgrow(panelLista, Priority.ALWAYS);

        VBox panelLateral = crearPanelLateralDetalle();
        panelLateral.setPrefWidth(355);
        panelLateral.setMinWidth(320);

        zonaTrabajo.getChildren().addAll(panelLista, panelLateral);
        root.getChildren().addAll(barraFiltros, filaMetricas, zonaTrabajo);

        ScrollPane scroll = new ScrollPane(root);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");

        cargarCursos();
        cargarDatos();

        return scroll;
    }

    private HBox crearBarraFiltros() {
        HBox box = new HBox(10);
        box.getStyleClass().add("card");
        box.setAlignment(Pos.CENTER_LEFT);

        Label lblCurso = new Label("Curso:");
        lblCurso.getStyleClass().add("section-title");

        cmbCurso = new ComboBox<>();
        cmbCurso.getItems().add("TODOS");
        cmbCurso.setValue("TODOS");
        cmbCurso.setPrefWidth(160);
        cmbCurso.setOnAction(e -> cargarDatos());

        Label lblEstado = new Label("Filtro:");
        lblEstado.getStyleClass().add("section-title");

        cmbFiltroEstado = new ComboBox<>();
        cmbFiltroEstado.getItems().addAll("TODOS", "CRÍTICO", "PREVENTIVO", "ESTABLE");
        cmbFiltroEstado.setValue("TODOS");
        cmbFiltroEstado.setPrefWidth(155);
        cmbFiltroEstado.setOnAction(e -> renderizarListaFiltrada());

        txtBuscar = new TextField();
        txtBuscar.setPromptText("Buscar alumno por nombre o RUT...");
        txtBuscar.setPrefWidth(235);
        txtBuscar.textProperty().addListener((obs, o, n) -> renderizarListaFiltrada());

        Region esp = new Region();
        HBox.setHgrow(esp, Priority.ALWAYS);

        Button btnRefrescar = new Button("Refrescar");
        btnRefrescar.getStyleClass().add("btn-secondary");
        btnRefrescar.setMinWidth(Region.USE_PREF_SIZE);
        btnRefrescar.setOnAction(e -> cargarDatos());

        box.getChildren().addAll(lblCurso, cmbCurso, lblEstado, cmbFiltroEstado, txtBuscar, esp, btnRefrescar);
        return box;
    }

    private HBox crearFilaMetricas() {
        HBox fila = new HBox(12);

        lblKpiPromedio = new Label("--");
        lblKpiAsistencia = new Label("--%");
        lblKpiCriticos = new Label("0");
        lblKpiObs = new Label("0");

        VBox c1 = crearTarjetaMetrica("Promedio General", lblKpiPromedio, "Escala 1.0 - 7.0 (Aprob. >= 4.0)", "#1d4ed8");
        VBox c2 = crearTarjetaMetrica("Asistencia Media", lblKpiAsistencia, "Umbral de alerta: < 85%", "#15803d");
        VBox c3 = crearTarjetaMetrica("Casos Críticos", lblKpiCriticos, "Nota < 4.0, Asist. < 85% o >= 3 obs.", "#dc2626");
        VBox c4 = crearTarjetaMetrica("Obs. Abiertas", lblKpiObs, "Requieren seguimiento", "#d97706");

        HBox.setHgrow(c1, Priority.ALWAYS);
        HBox.setHgrow(c2, Priority.ALWAYS);
        HBox.setHgrow(c3, Priority.ALWAYS);
        HBox.setHgrow(c4, Priority.ALWAYS);

        fila.getChildren().addAll(c1, c2, c3, c4);
        return fila;
    }

    private VBox crearTarjetaMetrica(String titulo, Label lblValor, String pie, String acentoHex) {
        VBox card = new VBox(4);
        card.getStyleClass().add("card");
        card.setStyle("-fx-border-color: " + acentoHex + "40; -fx-border-width: 1 1 1 4; -fx-border-radius: 10; -fx-background-radius: 10;");

        Label lblT = new Label(titulo);
        lblT.setStyle("-fx-text-fill: #475569; -fx-font-size: 12px; -fx-font-weight: bold;");

        lblValor.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: " + acentoHex + ";");

        Label lblP = new Label(pie);
        lblP.setStyle("-fx-text-fill: #64748b; -fx-font-size: 11px;");

        card.getChildren().addAll(lblT, lblValor, lblP);
        return card;
    }

    private VBox crearPanelListaAlumnos() {
        VBox card = new VBox(10);
        card.getStyleClass().add("card");
        card.setMinHeight(470);
        VBox.setVgrow(card, Priority.ALWAYS);

        HBox cabecera = new HBox(10);
        cabecera.setAlignment(Pos.CENTER_LEFT);

        Label lblTit = new Label("Panorama por Estudiante");
        lblTit.getStyleClass().add("section-title");

        Region esp = new Region();
        HBox.setHgrow(esp, Priority.ALWAYS);

        lblContadorLista = new Label("0 estudiantes");
        lblContadorLista.setStyle("-fx-text-fill: #64748b; -fx-font-size: 12px; -fx-font-weight: bold;");

        cabecera.getChildren().addAll(lblTit, esp, lblContadorLista);

        contenedorFilasAlumnos = new VBox(8);
        contenedorFilasAlumnos.setPadding(new Insets(2, 4, 2, 0));

        ScrollPane scrollLista = new ScrollPane(contenedorFilasAlumnos);
        scrollLista.setFitToWidth(true);
        scrollLista.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        VBox.setVgrow(scrollLista, Priority.ALWAYS);

        card.getChildren().addAll(cabecera, scrollLista);
        return card;
    }

    private VBox crearPanelLateralDetalle() {
        VBox card = new VBox(12);
        card.getStyleClass().add("card");

        Label lblTit = new Label("Ficha y Acción Rápida");
        lblTit.getStyleClass().add("section-title");

        lblDetalleBadge = new Label("SIN SELECCIÓN");
        lblDetalleBadge.setStyle("-fx-padding: 4 10; -fx-background-radius: 999; -fx-background-color: #e2e8f0; -fx-text-fill: #334155; -fx-font-weight: bold; -fx-font-size: 11px;");

        lblDetalleNombre = new Label("Selecciona un estudiante");
        lblDetalleNombre.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        lblDetalleNombre.setWrapText(true);

        lblDetalleSub = new Label("RUT: --  |  Curso: --");
        lblDetalleSub.setStyle("-fx-text-fill: #475569;");

        VBox bloqueProm = new VBox(4);
        lblDetallePromedio = new Label("Promedio (1.0 - 7.0): --");
        lblDetallePromedio.setStyle("-fx-font-weight: bold; -fx-text-fill: #1e293b;");
        pbDetallePromedio = new ProgressBar(0.0);
        pbDetallePromedio.setMaxWidth(Double.MAX_VALUE);
        pbDetallePromedio.setPrefHeight(10);
        bloqueProm.getChildren().addAll(lblDetallePromedio, pbDetallePromedio);

        VBox bloqueAsist = new VBox(4);
        lblDetalleAsistencia = new Label("Asistencia: --%");
        lblDetalleAsistencia.setStyle("-fx-font-weight: bold; -fx-text-fill: #1e293b;");
        pbDetalleAsistencia = new ProgressBar(0.0);
        pbDetalleAsistencia.setMaxWidth(Double.MAX_VALUE);
        pbDetalleAsistencia.setPrefHeight(10);
        bloqueAsist.getChildren().addAll(lblDetalleAsistencia, pbDetalleAsistencia);

        lblDetalleObs = new Label("Observaciones abiertas: --");
        lblDetalleObs.setStyle("-fx-font-weight: bold; -fx-text-fill: #334155;");

        card.getChildren().add(new Separator());

        lblDetalleRecomendacion = new Label("Haz clic en un estudiante de la lista para inspeccionar su rendimiento y asistencia.");
        lblDetalleRecomendacion.setWrapText(true);
        lblDetalleRecomendacion.setStyle("-fx-text-fill: #334155;");

        Region esp = new Region();
        VBox.setVgrow(esp, Priority.ALWAYS);

        VBox acciones = new VBox(8);
        if (onNavegarModulo != null) {
            Button btnNotas = new Button("Ir a Notas (1.0 - 7.0)");
            btnNotas.getStyleClass().add("btn-primary");
            btnNotas.setMaxWidth(Double.MAX_VALUE);
            btnNotas.setOnAction(e -> onNavegarModulo.accept("NOTAS"));

            Button btnAsist = new Button("Ir a Asistencia");
            btnAsist.getStyleClass().add("btn-secondary");
            btnAsist.setMaxWidth(Double.MAX_VALUE);
            btnAsist.setOnAction(e -> onNavegarModulo.accept("ASISTENCIAS"));

            Button btnObs = new Button("Ir a Observaciones");
            btnObs.getStyleClass().add("btn-secondary");
            btnObs.setMaxWidth(Double.MAX_VALUE);
            btnObs.setOnAction(e -> onNavegarModulo.accept("OBSERVACIONES"));

            acciones.getChildren().addAll(btnNotas, btnAsist, btnObs);
        }

        card.getChildren().addAll(
                lblTit,
                lblDetalleBadge,
                lblDetalleNombre,
                lblDetalleSub,
                bloqueProm,
                bloqueAsist,
                lblDetalleObs,
                lblDetalleRecomendacion,
                esp,
                acciones
        );
        return card;
    }

    private void cargarCursos() {
        try {
            List<String> cursos = alumnoDAO.listarCursos();
            String actual = cmbCurso.getValue();
            cmbCurso.getItems().setAll("TODOS");
            cmbCurso.getItems().addAll(cursos);
            if (actual != null && cmbCurso.getItems().contains(actual)) {
                cmbCurso.setValue(actual);
            } else {
                cmbCurso.setValue("TODOS");
            }
        } catch (SQLException e) {
            AlertaUtil.mostrarError("Error de BD", "No se pudieron cargar los cursos: " + e.getMessage());
        }
    }

    private void cargarDatos() {
        todosLosRegistros.clear();
        String curso = cmbCurso.getValue();

        double sumaProm = 0.0;
        int nConProm = 0;

        double sumaAsist = 0.0;
        int nConAsist = 0;

        int nCriticos = 0;
        int nObsAbiertas = 0;

        try {
            List<Alumno> alumnos = alumnoDAO.buscarPorCursoYTexto(curso, null);

            for (Alumno al : alumnos) {
                if ("RETIRADO".equalsIgnoreCase(al.getEstado())) {
                    continue;
                }

                double pctAsist = asistenciaDAO.calcularPorcentajeAsistencia(al.getId());
                List<Asistencia> asistencias = asistenciaDAO.listarPorAlumno(al.getId());
                boolean sinAsist = asistencias.isEmpty();

                if (!sinAsist) {
                    sumaAsist += pctAsist;
                    nConAsist++;
                }

                List<Nota> todasNotas = notaDAO.listarPorAlumno(al.getId());
                int countNotas = 0;
                double sumaPond = 0.0;
                double sumaPesos = 0.0;
                double sumaSimple = 0.0;

                for (Nota n : todasNotas) {
                    if (curso != null && !"TODOS".equalsIgnoreCase(curso)
                            && !curso.equalsIgnoreCase(n.getCurso())) {
                        continue;
                    }
                    countNotas++;
                    sumaPond += n.getCalificacion() * n.getPonderacion();
                    sumaPesos += n.getPonderacion();
                    sumaSimple += n.getCalificacion();
                }

                boolean tieneNotas = countNotas > 0;
                double prom = 0.0;
                if (tieneNotas) {
                    prom = (sumaPesos > 0.0)
                            ? Math.round((sumaPond / sumaPesos) * 10.0) / 10.0
                            : Math.round((sumaSimple / countNotas) * 10.0) / 10.0;
                    sumaProm += prom;
                    nConProm++;
                }

                List<Observacion> obsList = observacionDAO.listarPorAlumno(al.getId());
                int abiertas = 0;
                for (Observacion o : obsList) {
                    if (!"RESUELTA".equalsIgnoreCase(o.getEstado())) {
                        abiertas++;
                    }
                }
                nObsAbiertas += abiertas;

                List<String> razones = new ArrayList<>();
                if (tieneNotas && prom < 4.0) {
                    razones.add(String.format(Locale.US, "Prom %.1f (< 4.0)", prom));
                } else if (tieneNotas && prom < 5.0) {
                    razones.add(String.format(Locale.US, "Prom %.1f", prom));
                }

                if (!sinAsist && pctAsist < 85.0) {
                    razones.add(String.format(Locale.US, "Asist. %.0f%% (< 85%%)", pctAsist));
                } else if (!sinAsist && pctAsist < 90.0) {
                    razones.add(String.format(Locale.US, "Asist. %.0f%%", pctAsist));
                }

                if (abiertas >= 3) {
                    razones.add(abiertas + " obs. abiertas");
                } else if (abiertas > 0) {
                    razones.add(abiertas + " obs. abierta(s)");
                }

                boolean critico = (tieneNotas && prom < 4.0) || (!sinAsist && pctAsist < 85.0) || abiertas >= 3;
                boolean preventivo = !critico && ((tieneNotas && prom < 5.0) || (!sinAsist && pctAsist < 90.0) || abiertas > 0);

                int sev;
                String estadoTxt;
                if (critico) {
                    sev = 1;
                    estadoTxt = "CRÍTICO";
                    nCriticos++;
                } else if (preventivo) {
                    sev = 2;
                    estadoTxt = "PREVENTIVO";
                } else {
                    sev = 3;
                    estadoTxt = "ESTABLE";
                }

                String diag = razones.isEmpty() ? "Rendimiento y asistencia sin alertas" : String.join(" • ", razones);

                todosLosRegistros.add(new RegistroAlumnoDashboard(
                        al, sinAsist, pctAsist, tieneNotas, prom, countNotas,
                        abiertas, sev, estadoTxt, diag
                ));
            }

            todosLosRegistros.sort(Comparator
                    .comparingInt((RegistroAlumnoDashboard r) -> r.severidad)
                    .thenComparingDouble(r -> r.tieneNotas ? r.promedioPonderado : 7.0)
                    .thenComparingDouble(r -> r.sinAsistencia ? 100.0 : r.porcentajeAsistencia));

            lblKpiPromedio.setText(nConProm > 0
                    ? String.format(Locale.US, "%.1f", Math.round((sumaProm / nConProm) * 10.0) / 10.0)
                    : "--");
            lblKpiAsistencia.setText(nConAsist > 0
                    ? String.format(Locale.US, "%.0f%%", sumaAsist / nConAsist)
                    : "--%");
            lblKpiCriticos.setText(String.valueOf(nCriticos));
            lblKpiObs.setText(String.valueOf(nObsAbiertas));

            renderizarListaFiltrada();

        } catch (SQLException e) {
            AlertaUtil.mostrarError("Error de BD", "No se pudieron cargar los datos del panel: " + e.getMessage());
        }
    }

    private void renderizarListaFiltrada() {
        if (contenedorFilasAlumnos == null) {
            return;
        }
        contenedorFilasAlumnos.getChildren().clear();
        filaSeleccionadaVisual = null;

        String estadoSel = cmbFiltroEstado != null ? cmbFiltroEstado.getValue() : "TODOS";
        String query = txtBuscar != null ? txtBuscar.getText().trim().toLowerCase(Locale.ROOT) : "";

        List<RegistroAlumnoDashboard> visibles = new ArrayList<>();
        for (RegistroAlumnoDashboard r : todosLosRegistros) {
            boolean okEstado = estadoSel == null || "TODOS".equalsIgnoreCase(estadoSel) || estadoSel.equalsIgnoreCase(r.estadoTexto);
            boolean okTexto = query.isEmpty()
                    || r.alumno.getNombreCompleto().toLowerCase(Locale.ROOT).contains(query)
                    || (r.alumno.getRut() != null && r.alumno.getRut().toLowerCase(Locale.ROOT).contains(query));
            if (okEstado && okTexto) {
                visibles.add(r);
            }
        }

        lblContadorLista.setText(visibles.size() + " estudiante(s)");

        if (visibles.isEmpty()) {
            Label vacio = new Label("No hay estudiantes que coincidan con el filtro actual.");
            vacio.setStyle("-fx-text-fill: #64748b; -fx-padding: 16;");
            contenedorFilasAlumnos.getChildren().add(vacio);
            return;
        }

        for (int i = 0; i < visibles.size(); i++) {
            RegistroAlumnoDashboard r = visibles.get(i);
            VBox filaCard = construirFilaAlumno(r);
            contenedorFilasAlumnos.getChildren().add(filaCard);
            if (i == 0) {
                seleccionarFila(r, filaCard);
            }
        }
    }

    private VBox construirFilaAlumno(RegistroAlumnoDashboard r) {
        VBox fila = new VBox(6);
        fila.setPadding(new Insets(10, 12, 10, 12));
        aplicarEstiloFila(fila, r, false);

        HBox superior = new HBox(10);
        superior.setAlignment(Pos.CENTER_LEFT);

        Label lblBadge = new Label(r.estadoTexto);
        switch (r.severidad) {
            case 1:
                lblBadge.setStyle("-fx-padding: 2 8; -fx-background-radius: 6; -fx-background-color: #fee2e2; -fx-text-fill: #b91c1c; -fx-font-weight: bold; -fx-font-size: 11px;");
                break;
            case 2:
                lblBadge.setStyle("-fx-padding: 2 8; -fx-background-radius: 6; -fx-background-color: #fef3c7; -fx-text-fill: #b45309; -fx-font-weight: bold; -fx-font-size: 11px;");
                break;
            default:
                lblBadge.setStyle("-fx-padding: 2 8; -fx-background-radius: 6; -fx-background-color: #dcfce7; -fx-text-fill: #15803d; -fx-font-weight: bold; -fx-font-size: 11px;");
                break;
        }

        Label lblNombre = new Label(r.alumno.getNombreCompleto());
        lblNombre.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #0f172a;");

        Label lblCurso = new Label("•  " + r.alumno.getCurso());
        lblCurso.setStyle("-fx-text-fill: #64748b; -fx-font-size: 12px;");

        Region esp = new Region();
        HBox.setHgrow(esp, Priority.ALWAYS);

        String promStr = r.tieneNotas ? String.format(Locale.US, "Prom: %.1f", r.promedioPonderado) : "Prom: --";
        Label lblProm = new Label(promStr);
        lblProm.setStyle(r.tieneNotas && r.promedioPonderado < 4.0
                ? "-fx-font-weight: bold; -fx-text-fill: #dc2626;"
                : "-fx-font-weight: bold; -fx-text-fill: #0f172a;");

        String asistStr = r.sinAsistencia ? "Asist: --" : String.format(Locale.US, "Asist: %.0f%%", r.porcentajeAsistencia);
        Label lblAsist = new Label(asistStr);
        lblAsist.setStyle(!r.sinAsistencia && r.porcentajeAsistencia < 85.0
                ? "-fx-font-weight: bold; -fx-text-fill: #dc2626;"
                : "-fx-font-weight: bold; -fx-text-fill: #334155;");

        Label lblObs = new Label("Obs: " + r.observacionesAbiertas);
        lblObs.setStyle(r.observacionesAbiertas > 0
                ? "-fx-font-weight: bold; -fx-text-fill: #d97706;"
                : "-fx-text-fill: #64748b;");

        superior.getChildren().addAll(lblBadge, lblNombre, lblCurso, esp, lblProm, lblAsist, lblObs);

        Label lblDiag = new Label(r.diagnosticoCorto);
        lblDiag.setStyle("-fx-text-fill: #475569; -fx-font-size: 12px;");

        fila.getChildren().addAll(superior, lblDiag);

        fila.setOnMouseClicked(e -> seleccionarFila(r, fila));
        return fila;
    }

    private void aplicarEstiloFila(VBox fila, RegistroAlumnoDashboard r, boolean activa) {
        String bordeColor = r.severidad == 1 ? "#ef4444" : (r.severidad == 2 ? "#f59e0b" : "#22c55e");
        String fondo = activa ? "#eff6ff" : "#ffffff";
        String bordeAncho = activa ? "1.5 1.5 1.5 5" : "1 1 1 4";
        String bordeReal = activa ? "#2563eb" : (bordeColor + "66");

        fila.setStyle("-fx-background-color: " + fondo + ";"
                + "-fx-border-color: " + bordeReal + " " + bordeReal + " " + bordeReal + " " + bordeColor + ";"
                + "-fx-border-width: " + bordeAncho + ";"
                + "-fx-border-radius: 8;"
                + "-fx-background-radius: 8;"
                + "-fx-cursor: hand;");
    }

    private void seleccionarFila(RegistroAlumnoDashboard r, VBox filaCard) {
        if (filaSeleccionadaVisual != null && seleccionado != null) {
            aplicarEstiloFila(filaSeleccionadaVisual, seleccionado, false);
        }
        seleccionado = r;
        filaSeleccionadaVisual = filaCard;
        aplicarEstiloFila(filaCard, r, true);

        lblDetalleBadge.setText(r.estadoTexto);
        switch (r.severidad) {
            case 1:
                lblDetalleBadge.setStyle("-fx-padding: 4 10; -fx-background-radius: 999; -fx-background-color: #fee2e2; -fx-text-fill: #b91c1c; -fx-font-weight: bold; -fx-font-size: 11px;");
                break;
            case 2:
                lblDetalleBadge.setStyle("-fx-padding: 4 10; -fx-background-radius: 999; -fx-background-color: #fef3c7; -fx-text-fill: #b45309; -fx-font-weight: bold; -fx-font-size: 11px;");
                break;
            default:
                lblDetalleBadge.setStyle("-fx-padding: 4 10; -fx-background-radius: 999; -fx-background-color: #dcfce7; -fx-text-fill: #15803d; -fx-font-weight: bold; -fx-font-size: 11px;");
                break;
        }

        lblDetalleNombre.setText(r.alumno.getNombreCompleto());
        lblDetalleSub.setText("RUT: " + r.alumno.getRut() + "  |  Curso: " + r.alumno.getCurso());

        if (r.tieneNotas) {
            lblDetallePromedio.setText(String.format(Locale.US, "Promedio (1.0 - 7.0): %.1f (%d eval.)", r.promedioPonderado, r.cantidadNotas));
            lblDetallePromedio.setStyle(r.promedioPonderado < 4.0
                    ? "-fx-font-weight: bold; -fx-text-fill: #dc2626;"
                    : "-fx-font-weight: bold; -fx-text-fill: #15803d;");
            double normNota = Math.max(0.0, Math.min(1.0, (r.promedioPonderado - 1.0) / 6.0));
            pbDetallePromedio.setProgress(normNota);
        } else {
            lblDetallePromedio.setText("Promedio (1.0 - 7.0): Sin notas");
            lblDetallePromedio.setStyle("-fx-font-weight: bold; -fx-text-fill: #64748b;");
            pbDetallePromedio.setProgress(0.0);
        }

        if (r.sinAsistencia) {
            lblDetalleAsistencia.setText("Asistencia: Sin registros");
            lblDetalleAsistencia.setStyle("-fx-font-weight: bold; -fx-text-fill: #64748b;");
            pbDetalleAsistencia.setProgress(0.0);
        } else {
            lblDetalleAsistencia.setText(String.format(Locale.US, "Asistencia: %.1f%%", r.porcentajeAsistencia));
            lblDetalleAsistencia.setStyle(r.porcentajeAsistencia < 85.0
                    ? "-fx-font-weight: bold; -fx-text-fill: #dc2626;"
                    : "-fx-font-weight: bold; -fx-text-fill: #15803d;");
            pbDetalleAsistencia.setProgress(Math.max(0.0, Math.min(1.0, r.porcentajeAsistencia / 100.0)));
        }

        lblDetalleObs.setText("Observaciones abiertas: " + r.observacionesAbiertas);
        lblDetalleObs.setStyle(r.observacionesAbiertas > 0
                ? "-fx-font-weight: bold; -fx-text-fill: #d97706;"
                : "-fx-font-weight: bold; -fx-text-fill: #334155;");

        switch (r.severidad) {
            case 1:
                lblDetalleRecomendacion.setText("Prioridad alta (" + r.diagnosticoCorto + "). Revisa calificaciones pendientes, asistencia o cierre de observaciones.");
                break;
            case 2:
                lblDetalleRecomendacion.setText("Seguimiento preventivo (" + r.diagnosticoCorto + "). Conviene apoyar antes de la siguiente evaluación.");
                break;
            default:
                lblDetalleRecomendacion.setText("Estudiante con parámetros favorables en notas, asistencia y convivencia.");
                break;
        }
    }
}
