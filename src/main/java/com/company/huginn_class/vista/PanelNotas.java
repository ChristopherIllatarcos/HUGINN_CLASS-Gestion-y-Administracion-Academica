package com.company.huginn_class.vista;

import com.company.huginn_class.dao.AlumnoDAO;
import com.company.huginn_class.dao.NotaDAO;
import com.company.huginn_class.modelo.Alumno;
import com.company.huginn_class.modelo.Nota;
import com.company.huginn_class.utilidades.AlertaUtil;
import com.company.huginn_class.utilidades.ValidadorUtil;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import javafx.application.Platform;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class PanelNotas {

    private static final double PONDERACION_POR_DEFECTO = 25.0;

    private static class FilaLibroNotas {

        final Alumno alumno;
        final List<Nota> notasOrdenadas;
        final double promedio;
        final double sumaPesos;

        FilaLibroNotas(Alumno alumno, List<Nota> notasOrdenadas, double promedio, double sumaPesos) {
            this.alumno = alumno;
            this.notasOrdenadas = notasOrdenadas;
            this.promedio = promedio;
            this.sumaPesos = sumaPesos;
        }
    }

    private final AlumnoDAO alumnoDAO = new AlumnoDAO();
    private final NotaDAO notaDAO = new NotaDAO();

    private final ObservableList<Nota> listaNotas = FXCollections.observableArrayList();
    private final ObservableList<FilaLibroNotas> listaLibro = FXCollections.observableArrayList();

    private TableView<Nota> tablaNotas;
    private TableView<FilaLibroNotas> tablaLibro;
    private TabPane tabPaneVistas;

    private ComboBox<String> cmbCurso;
    private ComboBox<Alumno> cmbAlumno;
    private ComboBox<String> cmbFiltroAsignatura;

    private Label lblPromedioPonderado;
    private Label lblSumaPesos;

    private boolean cargandoDatos = false;
    private boolean actualizandoFiltroAsignatura = false;
    private int columnasExtraLibro = 0;

    public VBox getRoot() {
        VBox root = new VBox(14);

        HBox barraSuperior = crearBarraSuperior();
        HBox barraResumen = crearBarraResumen();

        VBox panelVistas = crearPanelVistas();
        VBox.setVgrow(panelVistas, Priority.ALWAYS);

        root.getChildren().addAll(barraSuperior, barraResumen, panelVistas);

        cargarCursos();
        cargarNotasYPromedio();

        return root;
    }

    private HBox crearBarraSuperior() {
        HBox box = new HBox(10);
        box.getStyleClass().add("card");
        box.setAlignment(Pos.CENTER_LEFT);

        Label lblCurso = new Label("Curso:");
        lblCurso.getStyleClass().add("section-title");

        cmbCurso = new ComboBox<>();
        cmbCurso.setPrefWidth(155);

        Label lblAlumno = new Label("Alumno (Detalle):");
        lblAlumno.getStyleClass().add("section-title");

        cmbAlumno = new ComboBox<>();
        cmbAlumno.setPrefWidth(240);
        configurarComboAlumno();

        Label lblAsig = new Label("Asignatura:");
        lblAsig.getStyleClass().add("section-title");

        cmbFiltroAsignatura = new ComboBox<>();
        cmbFiltroAsignatura.setEditable(true);
        cmbFiltroAsignatura.getItems().add("TODAS");
        cmbFiltroAsignatura.setValue("TODAS");
        cmbFiltroAsignatura.setPrefWidth(190);

        cmbCurso.setOnAction(e -> {
            if (!cargandoDatos) {
                columnasExtraLibro = 0;
                Platform.runLater(this::cargarAlumnosDelCurso);
            }
        });
        cmbAlumno.setOnAction(e -> {
            if (!cargandoDatos) {
                Platform.runLater(this::cargarNotasYPromedio);
            }
        });
        cmbFiltroAsignatura.setOnAction(e -> {
            if (!actualizandoFiltroAsignatura) {
                columnasExtraLibro = 0;
                Platform.runLater(this::cargarNotasYPromedio);
            }
        });

        box.getChildren().addAll(
                lblCurso, cmbCurso,
                lblAlumno, cmbAlumno,
                lblAsig, cmbFiltroAsignatura
        );
        return box;
    }

    private void configurarComboAlumno() {
        cmbAlumno.setCellFactory(lv -> new ListCell<Alumno>() {
            @Override
            protected void updateItem(Alumno item, boolean empty) {
                super.updateItem(item, empty);
                setText((empty || item == null) ? null : item.getNombreCompleto() + " (" + item.getRut() + ")");
            }
        });
        cmbAlumno.setButtonCell(new ListCell<Alumno>() {
            @Override
            protected void updateItem(Alumno item, boolean empty) {
                super.updateItem(item, empty);
                setText((empty || item == null) ? null : item.getNombreCompleto() + " (" + item.getRut() + ")");
            }
        });
    }

    private HBox crearBarraResumen() {
        HBox box = new HBox(16);
        box.getStyleClass().add("card");
        box.setAlignment(Pos.CENTER_LEFT);

        lblPromedioPonderado = new Label("Promedio Ponderado: --");
        lblPromedioPonderado.getStyleClass().add("section-title");

        lblSumaPesos = new Label("Ponderación acumulada: 0%");
        lblSumaPesos.getStyleClass().add("section-title");

        Region espaciador = new Region();
        HBox.setHgrow(espaciador, Priority.ALWAYS);

        Label lblEscala = new Label("Escala 1.0 - 7.0 (Aprobación >= 4.0) • Doble clic en N1..Nx + Enter para guardar");
        lblEscala.setStyle("-fx-text-fill: #64748b; -fx-font-size: 12px;");

        box.getChildren().addAll(lblPromedioPonderado, lblSumaPesos, espaciador, lblEscala);
        return box;
    }

    private VBox crearPanelVistas() {
        VBox box = new VBox(8);
        box.getStyleClass().add("card");
        VBox.setVgrow(box, Priority.ALWAYS);

        tabPaneVistas = new TabPane();
        tabPaneVistas.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        VBox.setVgrow(tabPaneVistas, Priority.ALWAYS);

        Tab tabLibro = new Tab("Libro de Clases (N1..Nx)", crearContenidoLibroClases());
        Tab tabDetalle = new Tab("Detalle por Alumno", crearContenidoDetalleAlumno());

        tabPaneVistas.getTabs().addAll(tabLibro, tabDetalle);
        box.getChildren().add(tabPaneVistas);
        return box;
    }

    private VBox crearContenidoLibroClases() {
        VBox contenedor = new VBox(8);
        contenedor.setStyle("-fx-padding: 10 4 4 4;");

        HBox barraLibro = new HBox(10);
        barraLibro.setAlignment(Pos.CENTER_LEFT);

        Label lblAyuda = new Label("Escribe o elige Asignatura arriba, doble clic en N1..Nx + Enter para guardar. Usa + Nueva Columna para agregar más.");
        lblAyuda.setStyle("-fx-text-fill: #64748b; -fx-font-size: 12px;");
        lblAyuda.setWrapText(true);
        lblAyuda.setMinWidth(180);
        HBox.setHgrow(lblAyuda, Priority.ALWAYS);

        Button btnAgregarColumna = new Button("+ Nueva Columna");
        btnAgregarColumna.getStyleClass().add("btn-secondary");
        btnAgregarColumna.setMinWidth(Region.USE_PREF_SIZE);
        btnAgregarColumna.setOnAction(e -> {
            columnasExtraLibro++;
            cargarSabanaLibroClases();
        });

        Button btnQuitarColumna = new Button("- Columna");
        btnQuitarColumna.getStyleClass().add("btn-secondary");
        btnQuitarColumna.setMinWidth(Region.USE_PREF_SIZE);
        btnQuitarColumna.setOnAction(e -> {
            if (columnasExtraLibro > 0) {
                columnasExtraLibro--;
                cargarSabanaLibroClases();
            }
        });

        barraLibro.getChildren().addAll(lblAyuda, btnAgregarColumna, btnQuitarColumna);

        tablaLibro = new TableView<>(listaLibro);
        tablaLibro.setEditable(true);
        tablaLibro.getSelectionModel().setCellSelectionEnabled(true);
        VBox.setVgrow(tablaLibro, Priority.ALWAYS);

        tablaLibro.getSelectionModel().selectedItemProperty().addListener((obs, oldFila, nuevaFila) -> {
            if (nuevaFila != null && nuevaFila.alumno != null && !listaLibro.isEmpty()) {
                seleccionarAlumnoEnCombo(nuevaFila.alumno);
            }
        });

        contenedor.getChildren().addAll(barraLibro, tablaLibro);
        return contenedor;
    }

    private VBox crearContenidoDetalleAlumno() {
        VBox contenedor = new VBox(8);
        contenedor.setStyle("-fx-padding: 10 4 4 4;");

        Label lblTitulo = new Label("Calificaciones Registradas");
        lblTitulo.getStyleClass().add("section-title");

        tablaNotas = new TableView<>(listaNotas);
        VBox.setVgrow(tablaNotas, Priority.ALWAYS);

        TableColumn<Nota, String> colAsig = new TableColumn<>("Asignatura");
        colAsig.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAsignatura()));
        colAsig.setPrefWidth(165);

        TableColumn<Nota, String> colEval = new TableColumn<>("Evaluación");
        colEval.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEvaluacion()));
        colEval.setPrefWidth(190);

        TableColumn<Nota, Double> colNota = new TableColumn<>("Nota");
        colNota.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getCalificacion()));
        colNota.setPrefWidth(85);
        colNota.setCellFactory(col -> new TableCell<Nota, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(String.format(Locale.US, "%.1f", item));
                    if (item < 4.0) {
                        setStyle("-fx-text-fill: #dc2626; -fx-font-weight: bold;");
                    } else {
                        setStyle("-fx-text-fill: #15803d; -fx-font-weight: bold;");
                    }
                }
            }
        });

        TableColumn<Nota, String> colPond = new TableColumn<>("Pond.");
        colPond.setCellValueFactory(c -> new SimpleStringProperty(
                String.format(Locale.US, "%.0f%%", c.getValue().getPonderacion())));
        colPond.setPrefWidth(85);

        TableColumn<Nota, String> colFecha = new TableColumn<>("Fecha");
        colFecha.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getFecha() != null ? c.getValue().getFecha().toString() : "-"));
        colFecha.setPrefWidth(115);

        tablaNotas.getColumns().addAll(colAsig, colEval, colNota, colPond, colFecha);

        contenedor.getChildren().addAll(lblTitulo, tablaNotas);
        return contenedor;
    }

    private String obtenerTextoAsignaturaActual() {
        if (cmbFiltroAsignatura == null) {
            return null;
        }
        String texto = (cmbFiltroAsignatura.isEditable() && cmbFiltroAsignatura.getEditor() != null)
                ? cmbFiltroAsignatura.getEditor().getText()
                : cmbFiltroAsignatura.getValue();
        if (texto == null || texto.isBlank()) {
            return null;
        }
        return texto.trim();
    }

    private void cargarCursos() {
        cargandoDatos = true;
        try {
            List<String> cursos = alumnoDAO.listarCursos();
            String actual = cmbCurso.getValue();
            cmbCurso.getItems().setAll(cursos);
            if (actual != null && cursos.contains(actual)) {
                cmbCurso.setValue(actual);
            } else if (!cursos.isEmpty()) {
                cmbCurso.setValue(cursos.get(0));
            }
            cargarAlumnosDelCursoInterno();
        } catch (SQLException e) {
            AlertaUtil.mostrarError("Error de BD", "No se pudieron cargar los cursos: " + e.getMessage());
        } finally {
            cargandoDatos = false;
        }
    }

    private void cargarAlumnosDelCurso() {
        cargandoDatos = true;
        try {
            cargarAlumnosDelCursoInterno();
            cargarNotasYPromedio();
        } finally {
            cargandoDatos = false;
        }
    }

    private void cargarAlumnosDelCursoInterno() {
        String curso = cmbCurso.getValue();
        cmbAlumno.getSelectionModel().clearSelection();
        if (curso == null || curso.isBlank()) {
            cmbAlumno.getItems().clear();
            return;
        }

        try {
            List<Alumno> alumnos = alumnoDAO.buscarPorCursoYTexto(curso, null);
            cmbAlumno.getItems().setAll(alumnos);
            if (!alumnos.isEmpty()) {
                cmbAlumno.getSelectionModel().select(0);
            } else {
                cmbAlumno.getItems().clear();
            }
        } catch (SQLException e) {
            AlertaUtil.mostrarError("Error de BD", "No se pudieron cargar los alumnos: " + e.getMessage());
        }
    }

    private void cargarNotasYPromedio() {
        listaNotas.clear();
        Alumno alumno = cmbAlumno.getValue();
        if (alumno == null) {
            actualizarEtiquetasPromedio(null, 0.0, 0.0);
            cargarSabanaLibroClases();
            return;
        }

        try {
            List<Nota> todas = notaDAO.listarPorAlumno(alumno.getId());

            Set<String> asignaturas = new LinkedHashSet<>();
            for (Nota n : todas) {
                if (n.getAsignatura() != null && !n.getAsignatura().isBlank()) {
                    asignaturas.add(n.getAsignatura().trim());
                }
            }

            String filtroActual = obtenerTextoAsignaturaActual();

            actualizandoFiltroAsignatura = true;
            try {
                cmbFiltroAsignatura.getSelectionModel().clearSelection();
                List<String> opcionesAsig = new ArrayList<>();
                opcionesAsig.add("TODAS");
                opcionesAsig.addAll(asignaturas);
                cmbFiltroAsignatura.getItems().setAll(opcionesAsig);

                if (filtroActual != null && !filtroActual.isBlank()) {
                    cmbFiltroAsignatura.setValue(filtroActual);
                    if (cmbFiltroAsignatura.isEditable() && cmbFiltroAsignatura.getEditor() != null) {
                        cmbFiltroAsignatura.getEditor().setText(filtroActual);
                    }
                } else {
                    cmbFiltroAsignatura.setValue("TODAS");
                }
            } finally {
                actualizandoFiltroAsignatura = false;
            }

            String asignaturaElegida = obtenerTextoAsignaturaActual();
            double sumaPesos = 0.0;
            double sumaPonderada = 0.0;

            for (Nota n : todas) {
                boolean coincide = asignaturaElegida == null
                        || "TODAS".equalsIgnoreCase(asignaturaElegida)
                        || asignaturaElegida.equalsIgnoreCase(n.getAsignatura());
                if (coincide) {
                    listaNotas.add(n);
                    sumaPesos += n.getPonderacion();
                    sumaPonderada += n.getCalificacion() * n.getPonderacion();
                }
            }

            double promedio = 0.0;
            if (!listaNotas.isEmpty()) {
                if (sumaPesos > 0.0) {
                    promedio = Math.round((sumaPonderada / sumaPesos) * 10.0) / 10.0;
                } else {
                    double sumaSimple = 0.0;
                    for (Nota n : listaNotas) {
                        sumaSimple += n.getCalificacion();
                    }
                    promedio = Math.round((sumaSimple / listaNotas.size()) * 10.0) / 10.0;
                }
            }

            actualizarEtiquetasPromedio(listaNotas.isEmpty() ? null : promedio, sumaPesos, promedio);
            cargarSabanaLibroClases();
        } catch (SQLException e) {
            AlertaUtil.mostrarError("Error de BD", "No se pudieron cargar las calificaciones: " + e.getMessage());
        }
    }

    private void cargarSabanaLibroClases() {
        if (tablaLibro == null) {
            return;
        }

        String curso = cmbCurso.getValue();
        String asignaturaElegida = obtenerTextoAsignaturaActual();

        tablaLibro.getSelectionModel().setCellSelectionEnabled(false);
        tablaLibro.getSelectionModel().clearSelection();
        tablaLibro.getFocusModel().focus(-1, null);
        tablaLibro.getColumns().clear();
        listaLibro.clear();

        if (curso == null || curso.isBlank()) {
            tablaLibro.getSelectionModel().setCellSelectionEnabled(true);
            return;
        }

        boolean filtrarAsignatura = asignaturaElegida != null && !"TODAS".equalsIgnoreCase(asignaturaElegida);

        try {
            List<Alumno> alumnosCurso = alumnoDAO.buscarPorCursoYTexto(curso, null);
            List<FilaLibroNotas> filas = new ArrayList<>();
            int maxEnBd = 5;

            for (Alumno al : alumnosCurso) {
                if ("RETIRADO".equalsIgnoreCase(al.getEstado())) {
                    continue;
                }

                List<Nota> todas = notaDAO.listarPorAlumno(al.getId());
                List<Nota> notasFiltradas = new ArrayList<>();
                double sumaPond = 0.0;
                double sumaPesos = 0.0;
                double sumaSimple = 0.0;

                for (Nota n : todas) {
                    boolean mismoCurso = curso.equalsIgnoreCase(n.getCurso());
                    boolean mismaAsig = !filtrarAsignatura || asignaturaElegida.equalsIgnoreCase(n.getAsignatura());
                    if (mismoCurso && mismaAsig) {
                        notasFiltradas.add(n);
                        sumaPond += n.getCalificacion() * n.getPonderacion();
                        sumaPesos += n.getPonderacion();
                        sumaSimple += n.getCalificacion();
                    }
                }

                notasFiltradas.sort(Comparator
                        .comparing((Nota n) -> n.getFecha() != null ? n.getFecha() : LocalDate.MIN)
                        .thenComparingInt(Nota::getId));

                if (notasFiltradas.size() > maxEnBd) {
                    maxEnBd = notasFiltradas.size();
                }

                double prom = 0.0;
                if (!notasFiltradas.isEmpty()) {
                    prom = (sumaPesos > 0.0)
                            ? Math.round((sumaPond / sumaPesos) * 10.0) / 10.0
                            : Math.round((sumaSimple / notasFiltradas.size()) * 10.0) / 10.0;
                }

                filas.add(new FilaLibroNotas(al, notasFiltradas, prom, sumaPesos));
            }

            int maxNotas = maxEnBd + Math.max(0, columnasExtraLibro);

            TableColumn<FilaLibroNotas, String> colAlumno = new TableColumn<>("Estudiante");
            colAlumno.setPrefWidth(220);
            colAlumno.setEditable(false);
            colAlumno.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().alumno.getNombreCompleto()));
            tablaLibro.getColumns().add(colAlumno);

            for (int i = 0; i < maxNotas; i++) {
                final int idx = i;
                TableColumn<FilaLibroNotas, String> colN = new TableColumn<>("N" + (i + 1));
                colN.setPrefWidth(72);
                colN.setEditable(true);
                colN.setCellValueFactory(c -> {
                    List<Nota> lista = c.getValue().notasOrdenadas;
                    if (idx < lista.size()) {
                        return new SimpleStringProperty(String.format(Locale.US, "%.1f", lista.get(idx).getCalificacion()));
                    }
                    return new SimpleStringProperty("-");
                });
                colN.setCellFactory(col -> crearCeldaEditableNota(idx, curso, filtrarAsignatura ? asignaturaElegida : null));
                tablaLibro.getColumns().add(colN);
            }

            TableColumn<FilaLibroNotas, String> colProm = new TableColumn<>("Prom");
            colProm.setPrefWidth(82);
            colProm.setEditable(false);
            colProm.setCellValueFactory(c -> {
                FilaLibroNotas f = c.getValue();
                if (f.notasOrdenadas.isEmpty()) {
                    return new SimpleStringProperty("--");
                }
                return new SimpleStringProperty(String.format(Locale.US, "%.1f", f.promedio));
            });
            colProm.setCellFactory(col -> new TableCell<FilaLibroNotas, String>() {
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null || "--".equals(item)) {
                        setText(empty ? null : "--");
                        setStyle("-fx-alignment: CENTER; -fx-font-weight: bold; -fx-text-fill: #64748b;");
                    } else {
                        setText(item);
                        double valor = Double.parseDouble(item);
                        if (valor < 4.0) {
                            setStyle("-fx-alignment: CENTER; -fx-font-weight: bold; -fx-background-color: #fee2e2; -fx-text-fill: #b91c1c;");
                        } else {
                            setStyle("-fx-alignment: CENTER; -fx-font-weight: bold; -fx-background-color: #dcfce7; -fx-text-fill: #15803d;");
                        }
                    }
                }
            });
            tablaLibro.getColumns().add(colProm);

            listaLibro.setAll(filas);
            tablaLibro.getSelectionModel().setCellSelectionEnabled(true);
        } catch (SQLException e) {
            tablaLibro.getSelectionModel().setCellSelectionEnabled(true);
            AlertaUtil.mostrarError("Error de BD", "No se pudo cargar el libro de notas: " + e.getMessage());
        }
    }

    private TableCell<FilaLibroNotas, String> crearCeldaEditableNota(int idxNota, String curso, String asignaturaFiltro) {
        return new TableCell<FilaLibroNotas, String>() {

            private TextField campoEdicion;

            @Override
            public void startEdit() {
                if (isEmpty() || getTableRow() == null || getTableRow().getItem() == null) {
                    return;
                }
                super.startEdit();
                if (campoEdicion == null) {
                    campoEdicion = new TextField();
                    campoEdicion.setStyle("-fx-alignment: CENTER;");
                    campoEdicion.setOnKeyPressed(ev -> {
                        if (ev.getCode() == KeyCode.ENTER) {
                            guardarDesdeCelda(campoEdicion.getText());
                        } else if (ev.getCode() == KeyCode.ESCAPE) {
                            cancelEdit();
                        }
                    });
                }

                String actual = getItem();
                if (actual == null || "-".equals(actual)) {
                    campoEdicion.setText("");
                    campoEdicion.setPromptText("1.0-7.0");
                } else {
                    campoEdicion.setText(actual);
                }

                setText(null);
                setGraphic(campoEdicion);
                campoEdicion.requestFocus();
                campoEdicion.selectAll();
            }

            @Override
            public void cancelEdit() {
                super.cancelEdit();
                setGraphic(null);
                actualizarVistaCelda(getItem(), isEmpty());
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setText(null);
                    setGraphic(null);
                    setStyle("");
                    return;
                }
                if (isEditing() && campoEdicion != null) {
                    setText(null);
                    setGraphic(campoEdicion);
                } else {
                    setGraphic(null);
                    actualizarVistaCelda(item, false);
                }
            }

            private void actualizarVistaCelda(String item, boolean empty) {
                if (empty || item == null || "-".equals(item)) {
                    setText(empty ? null : "-");
                    setStyle("-fx-alignment: CENTER; -fx-text-fill: #94a3b8;");
                } else {
                    setText(item);
                    double valor = Double.parseDouble(item);
                    if (valor < 4.0) {
                        setStyle("-fx-alignment: CENTER; -fx-text-fill: #dc2626; -fx-font-weight: bold;");
                    } else {
                        setStyle("-fx-alignment: CENTER; -fx-text-fill: #15803d; -fx-font-weight: bold;");
                    }
                }
            }

            private void guardarDesdeCelda(String textoIngresado) {
                FilaLibroNotas fila = getTableRow() != null ? getTableRow().getItem() : null;
                if (fila == null || fila.alumno == null) {
                    cancelEdit();
                    return;
                }

                Double notaValida = ValidadorUtil.parsearNota(textoIngresado);
                if (notaValida == null) {
                    AlertaUtil.mostrarAdvertencia("Nota inválida", "Ingresa una calificación válida entre 1.0 y 7.0 (ej. 5.5).");
                    if (campoEdicion != null) {
                        campoEdicion.requestFocus();
                        campoEdicion.selectAll();
                    }
                    return;
                }

                String asignaturaGuardar = asignaturaFiltro;
                if (asignaturaGuardar == null || asignaturaGuardar.isBlank()) {
                    String escrita = obtenerTextoAsignaturaActual();
                    if (escrita != null && !"TODAS".equalsIgnoreCase(escrita)) {
                        asignaturaGuardar = escrita;
                    }
                }

                if (asignaturaGuardar == null || asignaturaGuardar.isBlank()) {
                    if (idxNota < fila.notasOrdenadas.size()
                            && fila.notasOrdenadas.get(idxNota).getAsignatura() != null
                            && !fila.notasOrdenadas.get(idxNota).getAsignatura().isBlank()) {
                        asignaturaGuardar = fila.notasOrdenadas.get(idxNota).getAsignatura().trim();
                    } else {
                        asignaturaGuardar = "General";
                    }
                }

                try {
                    if (idxNota < fila.notasOrdenadas.size()) {
                        Nota existente = fila.notasOrdenadas.get(idxNota);
                        existente.setCalificacion(notaValida);
                        existente.setAsignatura(asignaturaGuardar);
                        notaDAO.actualizar(existente);
                    } else {
                        Nota nueva = new Nota();
                        nueva.setAlumnoId(fila.alumno.getId());
                        nueva.setCurso(curso);
                        nueva.setAsignatura(asignaturaGuardar);
                        nueva.setEvaluacion("N" + (idxNota + 1));
                        nueva.setCalificacion(notaValida);
                        nueva.setPonderacion(PONDERACION_POR_DEFECTO);
                        nueva.setFecha(LocalDate.now());
                        notaDAO.insertar(nueva);
                        columnasExtraLibro = 0;
                    }

                    setGraphic(null);
                    cancelEdit();
                    Platform.runLater(() -> cargarNotasYPromedio());
                } catch (SQLException e) {
                    AlertaUtil.mostrarError("Error al guardar", "No se pudo guardar la nota: " + e.getMessage());
                    cancelEdit();
                }
            }
        };
    }

    private void seleccionarAlumnoEnCombo(Alumno alumno) {
        if (alumno == null || cmbAlumno == null) {
            return;
        }
        cargandoDatos = true;
        try {
            for (Alumno item : cmbAlumno.getItems()) {
                if (item.getId() == alumno.getId()) {
                    cmbAlumno.setValue(item);
                    break;
                }
            }
        } finally {
            cargandoDatos = false;
        }
    }

    private void actualizarEtiquetasPromedio(Double promedioMostrar, double sumaPesos, double promedioColor) {
        if (promedioMostrar == null) {
            lblPromedioPonderado.setText("Promedio Ponderado: --");
            lblPromedioPonderado.setStyle("-fx-text-fill: #1e293b;");
        } else {
            lblPromedioPonderado.setText(String.format(Locale.US, "Promedio Ponderado: %.1f", promedioMostrar));
            if (promedioColor < 4.0) {
                lblPromedioPonderado.setStyle("-fx-text-fill: #dc2626;");
            } else {
                lblPromedioPonderado.setStyle("-fx-text-fill: #15803d;");
            }
        }
        lblSumaPesos.setText(String.format(Locale.US, "Ponderación acumulada: %.0f%%", sumaPesos));
    }
}
