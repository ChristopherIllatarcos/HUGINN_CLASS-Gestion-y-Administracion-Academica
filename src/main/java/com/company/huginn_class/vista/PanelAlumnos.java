package com.company.huginn_class.vista;

import com.company.huginn_class.dao.AlumnoDAO;
import com.company.huginn_class.dao.AsistenciaDAO;
import com.company.huginn_class.dao.NotaDAO;
import com.company.huginn_class.dao.ObservacionDAO;
import com.company.huginn_class.modelo.Alumno;
import com.company.huginn_class.utilidades.AlertaUtil;
import com.company.huginn_class.utilidades.GeneradorPDF;
import com.company.huginn_class.utilidades.ValidadorUtil;
import java.io.File;
import java.sql.SQLException;
import java.util.List;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

public class PanelAlumnos {

    private final Stage stage;
    private final AlumnoDAO alumnoDAO = new AlumnoDAO();
    private final AsistenciaDAO asistenciaDAO = new AsistenciaDAO();
    private final NotaDAO notaDAO = new NotaDAO();
    private final ObservacionDAO observacionDAO = new ObservacionDAO();

    private final ObservableList<Alumno> datosAlumnos = FXCollections.observableArrayList();
    private TableView<Alumno> tablaAlumnos;

    private ComboBox<String> cmbFiltroCurso;
    private TextField txtBuscar;

    private TextField txtRut;
    private TextField txtNombre;
    private TextField txtApellido;
    private TextField txtCurso;
    private TextField txtTelefono;
    private TextField txtCorreo;
    private ComboBox<String> cmbEstado;

    private Alumno alumnoSeleccionado;

    public PanelAlumnos(Stage stage) {
        this.stage = stage;
    }

    public VBox getRoot() {
        VBox root = new VBox(14);

        HBox barraFiltros = crearBarraFiltros();

        HBox cuerpo = new HBox(14);
        VBox.setVgrow(cuerpo, Priority.ALWAYS);

        VBox panelTabla = crearPanelTabla();
        HBox.setHgrow(panelTabla, Priority.ALWAYS);

        VBox panelFormulario = crearPanelFormulario();
        panelFormulario.setPrefWidth(340);

        cuerpo.getChildren().addAll(panelTabla, panelFormulario);
        root.getChildren().addAll(barraFiltros, cuerpo);

        cargarCursos();
        refrescarTabla();

        return root;
    }

    private HBox crearBarraFiltros() {
        HBox box = new HBox(10);
        box.getStyleClass().add("card");
        box.setAlignment(Pos.CENTER_LEFT);

        Label lblCurso = new Label("Curso:");
        lblCurso.getStyleClass().add("section-title");

        cmbFiltroCurso = new ComboBox<>();
        cmbFiltroCurso.getItems().add("TODOS");
        cmbFiltroCurso.setValue("TODOS");
        cmbFiltroCurso.setPrefWidth(150);

        txtBuscar = new TextField();
        txtBuscar.setPromptText("Buscar por RUT, nombre o apellido...");
        HBox.setHgrow(txtBuscar, Priority.ALWAYS);

        Button btnBuscar = new Button("Filtrar");
        btnBuscar.getStyleClass().add("btn-primary");

        Button btnLimpiarFiltro = new Button("Limpiar");
        btnLimpiarFiltro.getStyleClass().add("btn-secondary");

        Button btnExportarPdf = new Button("Exportar Ficha PDF");
        btnExportarPdf.getStyleClass().add("btn-pdf");

        cmbFiltroCurso.setOnAction(e -> refrescarTabla());
        btnBuscar.setOnAction(e -> refrescarTabla());
        txtBuscar.setOnAction(e -> refrescarTabla());
        btnLimpiarFiltro.setOnAction(e -> {
            cmbFiltroCurso.setValue("TODOS");
            txtBuscar.clear();
            refrescarTabla();
        });
        btnExportarPdf.setOnAction(e -> exportarFichaPdf());

        box.getChildren().addAll(lblCurso, cmbFiltroCurso, txtBuscar, btnBuscar, btnLimpiarFiltro, btnExportarPdf);
        return box;
    }

    private VBox crearPanelTabla() {
        VBox box = new VBox(8);
        box.getStyleClass().add("card");

        Label lblTitulo = new Label("Nómina de Alumnos");
        lblTitulo.getStyleClass().add("section-title");

        tablaAlumnos = new TableView<>(datosAlumnos);
        VBox.setVgrow(tablaAlumnos, Priority.ALWAYS);

        TableColumn<Alumno, String> colRut = new TableColumn<>("RUT");
        colRut.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRut()));
        colRut.setPrefWidth(120);

        TableColumn<Alumno, String> colNombre = new TableColumn<>("Nombre Completo");
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreCompleto()));
        colNombre.setPrefWidth(210);

        TableColumn<Alumno, String> colCurso = new TableColumn<>("Curso");
        colCurso.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCurso()));
        colCurso.setPrefWidth(110);

        TableColumn<Alumno, String> colTelefono = new TableColumn<>("Tel. Apoderado");
        colTelefono.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTelefonoApoderado()));
        colTelefono.setPrefWidth(130);

        TableColumn<Alumno, String> colEstado = new TableColumn<>("Estado");
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colEstado.setPrefWidth(100);

        tablaAlumnos.getColumns().addAll(colRut, colNombre, colCurso, colTelefono, colEstado);

        tablaAlumnos.setRowFactory(tv -> {
            return new TableRow<>() {
                @Override
                protected void updateItem(Alumno item, boolean empty) {
                    super.updateItem(item, empty);
                    getStyleClass().removeAll("fila-activo", "fila-licencia", "fila-retirado");
                    if (item != null && !empty && item.getEstado() != null) {
                        switch (item.getEstado().toUpperCase()) {
                            case "ACTIVO":
                                getStyleClass().add("fila-activo");
                                break;
                            case "LICENCIA":
                                getStyleClass().add("fila-licencia");
                                break;
                            case "RETIRADO":
                                getStyleClass().add("fila-retirado");
                                break;
                            default:
                                break;
                        }
                    }
                }
            };
        });

        tablaAlumnos.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                cargarEnFormulario(newVal);
            }
        });

        box.getChildren().addAll(lblTitulo, tablaAlumnos);
        return box;
    }

    private VBox crearPanelFormulario() {
        VBox box = new VBox(10);
        box.getStyleClass().add("card");

        Label lblTitulo = new Label("Ficha de Alumno");
        lblTitulo.getStyleClass().add("section-title");

        txtRut = new TextField();
        txtRut.setPromptText("RUT (ej. 12.345.678-9)");

        txtNombre = new TextField();
        txtNombre.setPromptText("Nombres");

        txtApellido = new TextField();
        txtApellido.setPromptText("Apellidos");

        txtCurso = new TextField();
        txtCurso.setPromptText("Curso (ej. 4° Medio A)");

        txtTelefono = new TextField();
        txtTelefono.setPromptText("Teléfono apoderado");

        txtCorreo = new TextField();
        txtCorreo.setPromptText("Correo apoderado");

        cmbEstado = new ComboBox<>();
        cmbEstado.getItems().addAll("ACTIVO", "LICENCIA", "RETIRADO");
        cmbEstado.setValue("ACTIVO");
        cmbEstado.setMaxWidth(Double.MAX_VALUE);

        Button btnGuardar = new Button("Guardar Alumno");
        btnGuardar.getStyleClass().add("btn-primary");
        btnGuardar.setMaxWidth(Double.MAX_VALUE);
        btnGuardar.setOnAction(e -> guardarAlumno());

        Button btnNuevo = new Button("Nuevo / Limpiar");
        btnNuevo.getStyleClass().add("btn-secondary");
        btnNuevo.setMaxWidth(Double.MAX_VALUE);
        btnNuevo.setOnAction(e -> limpiarFormulario());

        box.getChildren().addAll(
                lblTitulo,
                new Label("RUT"), txtRut,
                new Label("Nombre"), txtNombre,
                new Label("Apellido"), txtApellido,
                new Label("Curso"), txtCurso,
                new Label("Teléfono Apoderado"), txtTelefono,
                new Label("Correo Apoderado"), txtCorreo,
                new Label("Estado"), cmbEstado,
                btnGuardar,
                btnNuevo
        );
        return box;
    }

    private void cargarCursos() {
        try {
            List<String> cursos = alumnoDAO.listarCursos();
            String seleccionado = cmbFiltroCurso.getValue();
            cmbFiltroCurso.getItems().setAll("TODOS");
            cmbFiltroCurso.getItems().addAll(cursos);
            if (seleccionado != null && cmbFiltroCurso.getItems().contains(seleccionado)) {
                cmbFiltroCurso.setValue(seleccionado);
            } else {
                cmbFiltroCurso.setValue("TODOS");
            }
        } catch (SQLException e) {
            AlertaUtil.mostrarError("Error de BD", "No se pudieron cargar los cursos: " + e.getMessage());
        }
    }

    private void refrescarTabla() {
        try {
            String curso = cmbFiltroCurso.getValue();
            String texto = txtBuscar.getText();
            List<Alumno> resultados = alumnoDAO.buscarPorCursoYTexto(curso, texto);
            datosAlumnos.setAll(resultados);
        } catch (SQLException e) {
            AlertaUtil.mostrarError("Error de BD", "No se pudo consultar la nómina: " + e.getMessage());
        }
    }

    private void cargarEnFormulario(Alumno alumno) {
        this.alumnoSeleccionado = alumno;
        txtRut.setText(alumno.getRut());
        txtNombre.setText(alumno.getNombre());
        txtApellido.setText(alumno.getApellido());
        txtCurso.setText(alumno.getCurso());
        txtTelefono.setText(alumno.getTelefonoApoderado());
        txtCorreo.setText(alumno.getCorreoApoderado());
        cmbEstado.setValue(alumno.getEstado() != null ? alumno.getEstado() : "ACTIVO");
    }

    private void limpiarFormulario() {
        this.alumnoSeleccionado = null;
        tablaAlumnos.getSelectionModel().clearSelection();
        txtRut.clear();
        txtNombre.clear();
        txtApellido.clear();
        txtCurso.clear();
        txtTelefono.clear();
        txtCorreo.clear();
        cmbEstado.setValue("ACTIVO");
        txtRut.requestFocus();
    }

    private void guardarAlumno() {
        if (!ValidadorUtil.esRutValido(txtRut.getText())) {
            AlertaUtil.mostrarAdvertencia("RUT inválido", "Ingresa un RUT chileno válido antes de guardar.");
            return;
        }
        if (ValidadorUtil.esTextoVacio(txtNombre.getText())
                || ValidadorUtil.esTextoVacio(txtApellido.getText())
                || ValidadorUtil.esTextoVacio(txtCurso.getText())) {
            AlertaUtil.mostrarAdvertencia("Campos requeridos", "Completa nombre, apellido y curso del alumno.");
            return;
        }

        Alumno a = (alumnoSeleccionado != null) ? alumnoSeleccionado : new Alumno();
        a.setRut(ValidadorUtil.formatearRut(txtRut.getText()));
        a.setNombre(txtNombre.getText().trim());
        a.setApellido(txtApellido.getText().trim());
        a.setCurso(txtCurso.getText().trim());
        a.setTelefonoApoderado(txtTelefono.getText() != null ? txtTelefono.getText().trim() : "");
        a.setCorreoApoderado(txtCorreo.getText() != null ? txtCorreo.getText().trim() : "");
        a.setEstado(cmbEstado.getValue());

        try {
            if (a.getId() == 0) {
                alumnoDAO.insertar(a);
                AlertaUtil.mostrarInfo("Registro guardado", "Alumno agregado a HUGINN CLASS.");
            } else {
                alumnoDAO.actualizar(a);
                AlertaUtil.mostrarInfo("Registro actualizado", "Datos del alumno actualizados.");
            }
            cargarCursos();
            refrescarTabla();
            limpiarFormulario();
        } catch (SQLException e) {
            AlertaUtil.mostrarError("Error al guardar", "No se pudo guardar el alumno: " + e.getMessage());
        }
    }

    private void exportarFichaPdf() {
        Alumno seleccionado = tablaAlumnos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            AlertaUtil.mostrarAdvertencia("Sin selección", "Selecciona un alumno en la tabla para exportar su ficha PDF.");
            return;
        }

        FileChooser chooser = new FileChooser();
        chooser.setTitle("Guardar Ficha de Alumno en PDF");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Archivo PDF (*.pdf)", "*.pdf"));
        chooser.setInitialFileName("Ficha_" + seleccionado.getApellido().replaceAll("\\s+", "_") + ".pdf");

        File archivo = chooser.showSaveDialog(stage);
        if (archivo == null) {
            return;
        }

        try {
            double porcentajeAsistencia = asistenciaDAO.calcularPorcentajeAsistencia(seleccionado.getId());
            var notas = notaDAO.listarPorAlumno(seleccionado.getId());
            var observaciones = observacionDAO.listarPorAlumno(seleccionado.getId());

            GeneradorPDF.exportarFichaAlumno(
                    archivo, seleccionado, porcentajeAsistencia, notas, observaciones);

            AlertaUtil.mostrarInfo("PDF generado", "Ficha guardada en:\n" + archivo.getAbsolutePath());
        } catch (Exception e) {
            AlertaUtil.mostrarError("Error al exportar PDF", "No se pudo generar el PDF: " + e.getMessage());
        }
    }
}
