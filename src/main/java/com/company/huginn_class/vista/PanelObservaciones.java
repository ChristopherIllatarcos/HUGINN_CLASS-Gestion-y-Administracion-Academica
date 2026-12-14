package com.company.huginn_class.vista;

import com.company.huginn_class.dao.AlumnoDAO;
import com.company.huginn_class.dao.ObservacionDAO;
import com.company.huginn_class.modelo.Alumno;
import com.company.huginn_class.modelo.Observacion;
import com.company.huginn_class.utilidades.AlertaUtil;
import com.company.huginn_class.utilidades.ValidadorUtil;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class PanelObservaciones {

    private final AlumnoDAO alumnoDAO = new AlumnoDAO();
    private final ObservacionDAO observacionDAO = new ObservacionDAO();

    private final ObservableList<Observacion> listaObservaciones = FXCollections.observableArrayList();
    private TableView<Observacion> tablaObservaciones;

    private ComboBox<String> cmbCurso;
    private ComboBox<Alumno> cmbAlumno;
    private ComboBox<String> cmbFiltroCategoria;

    private Label lblAbiertas;
    private Label lblResueltas;

    private DatePicker dpFecha;
    private ComboBox<String> cmbCategoria;
    private TextField txtAutor;
    private ComboBox<String> cmbEstado;
    private TextArea txtDetalle;

    public VBox getRoot() {
        VBox root = new VBox(14);

        HBox barraSuperior = crearBarraSuperior();
        HBox barraResumen = crearBarraResumen();

        HBox cuerpo = new HBox(14);
        VBox.setVgrow(cuerpo, Priority.ALWAYS);

        VBox panelTabla = crearPanelTabla();
        HBox.setHgrow(panelTabla, Priority.ALWAYS);

        VBox panelForm = crearPanelFormulario();
        panelForm.setPrefWidth(350);

        cuerpo.getChildren().addAll(panelTabla, panelForm);
        root.getChildren().addAll(barraSuperior, barraResumen, cuerpo);

        cargarCursos();
        cargarObservaciones();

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

        Label lblAlumno = new Label("Alumno:");
        lblAlumno.getStyleClass().add("section-title");

        cmbAlumno = new ComboBox<>();
        cmbAlumno.setPrefWidth(240);
        configurarComboAlumno();

        Label lblCat = new Label("Categoría:");
        lblCat.getStyleClass().add("section-title");

        cmbFiltroCategoria = new ComboBox<>();
        cmbFiltroCategoria.getItems().addAll("TODAS", "POSITIVA", "ACADEMICA", "CONVIVENCIA");
        cmbFiltroCategoria.setValue("TODAS");
        cmbFiltroCategoria.setPrefWidth(160);

        cmbCurso.setOnAction(e -> cargarAlumnosDelCurso());
        cmbAlumno.setOnAction(e -> cargarObservaciones());
        cmbFiltroCategoria.setOnAction(e -> cargarObservaciones());

        box.getChildren().addAll(
                lblCurso, cmbCurso,
                lblAlumno, cmbAlumno,
                lblCat, cmbFiltroCategoria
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

        lblAbiertas = new Label("Abiertas: 0");
        lblAbiertas.getStyleClass().add("section-title");
        lblAbiertas.setStyle("-fx-text-fill: #d97706;");

        lblResueltas = new Label("Resueltas: 0");
        lblResueltas.getStyleClass().add("section-title");
        lblResueltas.setStyle("-fx-text-fill: #15803d;");

        Region espaciador = new Region();
        HBox.setHgrow(espaciador, Priority.ALWAYS);

        Button btnCambiarEstado = new Button("Alternar Estado Seleccionada");
        btnCambiarEstado.getStyleClass().add("btn-secondary");
        btnCambiarEstado.setOnAction(e -> alternarEstadoSeleccionada());

        box.getChildren().addAll(lblAbiertas, lblResueltas, espaciador, btnCambiarEstado);
        return box;
    }

    private VBox crearPanelTabla() {
        VBox box = new VBox(8);
        box.getStyleClass().add("card");

        Label lblTitulo = new Label("Historial de Observaciones");
        lblTitulo.getStyleClass().add("section-title");

        tablaObservaciones = new TableView<>(listaObservaciones);
        VBox.setVgrow(tablaObservaciones, Priority.ALWAYS);

        TableColumn<Observacion, String> colFecha = new TableColumn<>("Fecha");
        colFecha.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getFecha() != null ? c.getValue().getFecha().toString() : "-"));
        colFecha.setPrefWidth(105);

        TableColumn<Observacion, String> colCat = new TableColumn<>("Categoría");
        colCat.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCategoria()));
        colCat.setPrefWidth(125);

        TableColumn<Observacion, String> colAutor = new TableColumn<>("Autor");
        colAutor.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAutor()));
        colAutor.setPrefWidth(140);

        TableColumn<Observacion, String> colEstado = new TableColumn<>("Estado");
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colEstado.setPrefWidth(105);
        colEstado.setCellFactory(col -> new TableCell<Observacion, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    if ("ABIERTA".equalsIgnoreCase(item)) {
                        setStyle("-fx-text-fill: #d97706; -fx-font-weight: bold;");
                    } else {
                        setStyle("-fx-text-fill: #15803d; -fx-font-weight: bold;");
                    }
                }
            }
        });

        TableColumn<Observacion, String> colDetalle = new TableColumn<>("Detalle");
        colDetalle.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDetalle()));
        colDetalle.setPrefWidth(300);

        tablaObservaciones.getColumns().addAll(colFecha, colCat, colAutor, colEstado, colDetalle);
        box.getChildren().addAll(lblTitulo, tablaObservaciones);
        return box;
    }

    private VBox crearPanelFormulario() {
        VBox box = new VBox(10);
        box.getStyleClass().add("card");

        Label lblTitulo = new Label("Nueva Observación");
        lblTitulo.getStyleClass().add("section-title");

        dpFecha = new DatePicker(LocalDate.now());
        dpFecha.setMaxWidth(Double.MAX_VALUE);

        cmbCategoria = new ComboBox<>();
        cmbCategoria.getItems().addAll("POSITIVA", "ACADEMICA", "CONVIVENCIA");
        cmbCategoria.setValue("ACADEMICA");
        cmbCategoria.setMaxWidth(Double.MAX_VALUE);

        txtAutor = new TextField();
        txtAutor.setPromptText("Docente / Coordinador / Autor");

        cmbEstado = new ComboBox<>();
        cmbEstado.getItems().addAll("ABIERTA", "RESUELTA");
        cmbEstado.setValue("ABIERTA");
        cmbEstado.setMaxWidth(Double.MAX_VALUE);

        txtDetalle = new TextArea();
        txtDetalle.setPromptText("Describe la observación, acuerdo o seguimiento...");
        txtDetalle.setPrefRowCount(4);
        txtDetalle.setWrapText(true);
        VBox.setVgrow(txtDetalle, Priority.ALWAYS);

        Button btnGuardar = new Button("Registrar Observación");
        btnGuardar.getStyleClass().add("btn-primary");
        btnGuardar.setMaxWidth(Double.MAX_VALUE);
        btnGuardar.setOnAction(e -> guardarObservacion());

        Button btnLimpiar = new Button("Limpiar Campos");
        btnLimpiar.getStyleClass().add("btn-secondary");
        btnLimpiar.setMaxWidth(Double.MAX_VALUE);
        btnLimpiar.setOnAction(e -> limpiarFormulario());

        box.getChildren().addAll(
                lblTitulo,
                new Label("Fecha"), dpFecha,
                new Label("Categoría"), cmbCategoria,
                new Label("Autor / Docente"), txtAutor,
                new Label("Estado"), cmbEstado,
                new Label("Detalle"), txtDetalle,
                btnGuardar,
                btnLimpiar
        );
        return box;
    }

    private void cargarCursos() {
        try {
            List<String> cursos = alumnoDAO.listarCursos();
            String actual = cmbCurso.getValue();
            cmbCurso.getItems().setAll(cursos);
            if (actual != null && cursos.contains(actual)) {
                cmbCurso.setValue(actual);
            } else if (!cursos.isEmpty()) {
                cmbCurso.setValue(cursos.get(0));
            }
            cargarAlumnosDelCurso();
        } catch (SQLException e) {
            AlertaUtil.mostrarError("Error de BD", "No se pudieron cargar los cursos: " + e.getMessage());
        }
    }

    private void cargarAlumnosDelCurso() {
        String curso = cmbCurso.getValue();
        cmbAlumno.getItems().clear();
        if (curso == null || curso.isBlank()) {
            cargarObservaciones();
            return;
        }

        try {
            List<Alumno> alumnos = alumnoDAO.buscarPorCursoYTexto(curso, null);
            cmbAlumno.getItems().setAll(alumnos);
            if (!alumnos.isEmpty()) {
                cmbAlumno.setValue(alumnos.get(0));
            }
            cargarObservaciones();
        } catch (SQLException e) {
            AlertaUtil.mostrarError("Error de BD", "No se pudieron cargar los alumnos: " + e.getMessage());
        }
    }

    private void cargarObservaciones() {
        listaObservaciones.clear();
        Alumno alumno = cmbAlumno.getValue();
        if (alumno == null) {
            lblAbiertas.setText("Abiertas: 0");
            lblResueltas.setText("Resueltas: 0");
            return;
        }

        try {
            List<Observacion> todas = observacionDAO.listarPorAlumno(alumno.getId());
            int abiertas = 0;
            int resueltas = 0;

            String filtroCat = cmbFiltroCategoria.getValue();
            for (Observacion o : todas) {
                if ("RESUELTA".equalsIgnoreCase(o.getEstado())) {
                    resueltas++;
                } else {
                    abiertas++;
                }

                boolean coincide = filtroCat == null
                        || "TODAS".equalsIgnoreCase(filtroCat)
                        || filtroCat.equalsIgnoreCase(o.getCategoria());
                if (coincide) {
                    listaObservaciones.add(o);
                }
            }

            lblAbiertas.setText("Abiertas: " + abiertas);
            lblResueltas.setText("Resueltas: " + resueltas);
        } catch (SQLException e) {
            AlertaUtil.mostrarError("Error de BD", "No se pudieron cargar las observaciones: " + e.getMessage());
        }
    }

    private void guardarObservacion() {
        Alumno alumno = cmbAlumno.getValue();
        if (alumno == null) {
            AlertaUtil.mostrarAdvertencia("Sin alumno", "Selecciona un alumno antes de registrar una observación.");
            return;
        }

        if (ValidadorUtil.esTextoVacio(txtAutor.getText()) || ValidadorUtil.esTextoVacio(txtDetalle.getText())) {
            AlertaUtil.mostrarAdvertencia("Campos requeridos", "Completa el autor y el detalle de la observación.");
            return;
        }

        Observacion obs = new Observacion();
        obs.setAlumnoId(alumno.getId());
        obs.setCurso(alumno.getCurso());
        obs.setFecha(dpFecha.getValue() != null ? dpFecha.getValue() : LocalDate.now());
        obs.setCategoria(cmbCategoria.getValue());
        obs.setAutor(txtAutor.getText().trim());
        obs.setDetalle(txtDetalle.getText().trim());
        obs.setEstado(cmbEstado.getValue());

        try {
            observacionDAO.insertar(obs);
            AlertaUtil.mostrarInfo("Observación registrada", "Se guardó la observación en la bitácora del alumno.");
            cargarObservaciones();
            limpiarFormulario();
        } catch (SQLException e) {
            AlertaUtil.mostrarError("Error al guardar", "No se pudo guardar la observación: " + e.getMessage());
        }
    }

    private void alternarEstadoSeleccionada() {
        Observacion seleccionada = tablaObservaciones.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            AlertaUtil.mostrarAdvertencia("Sin selección", "Selecciona una observación en la tabla para cambiar su estado.");
            return;
        }

        String nuevoEstado = "ABIERTA".equalsIgnoreCase(seleccionada.getEstado()) ? "RESUELTA" : "ABIERTA";
        try {
            if (observacionDAO.cambiarEstado(seleccionada.getId(), nuevoEstado)) {
                cargarObservaciones();
            }
        } catch (SQLException e) {
            AlertaUtil.mostrarError("Error al actualizar", "No se pudo cambiar el estado: " + e.getMessage());
        }
    }

    private void limpiarFormulario() {
        dpFecha.setValue(LocalDate.now());
        cmbCategoria.setValue("ACADEMICA");
        txtAutor.clear();
        cmbEstado.setValue("ABIERTA");
        txtDetalle.clear();
        txtAutor.requestFocus();
    }
}