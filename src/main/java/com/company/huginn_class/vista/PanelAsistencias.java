package com.company.huginn_class.vista;

import com.company.huginn_class.dao.AlumnoDAO;
import com.company.huginn_class.dao.AsistenciaDAO;
import com.company.huginn_class.modelo.Alumno;
import com.company.huginn_class.modelo.Asistencia;
import com.company.huginn_class.utilidades.AlertaUtil;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class PanelAsistencias {

    public static class FilaAsistencia {

        private final int alumnoId;
        private final String rut;
        private final String nombreAlumno;
        private final String curso;
        private final double porcentajeAcumulado;
        private String estado;
        private String observacion;

        public FilaAsistencia(int alumnoId, String rut, String nombreAlumno, String curso,
                double porcentajeAcumulado, String estado, String observacion) {
            this.alumnoId = alumnoId;
            this.rut = rut;
            this.nombreAlumno = nombreAlumno;
            this.curso = curso;
            this.porcentajeAcumulado = porcentajeAcumulado;
            this.estado = estado;
            this.observacion = observacion;
        }

        public int getAlumnoId() {
            return alumnoId;
        }

        public String getRut() {
            return rut;
        }

        public String getNombreAlumno() {
            return nombreAlumno;
        }

        public String getCurso() {
            return curso;
        }

        public double getPorcentajeAcumulado() {
            return porcentajeAcumulado;
        }

        public String getEstado() {
            return estado;
        }

        public void setEstado(String estado) {
            this.estado = estado;
        }

        public String getObservacion() {
            return observacion;
        }

        public void setObservacion(String observacion) {
            this.observacion = observacion;
        }
    }

    private final AlumnoDAO alumnoDAO = new AlumnoDAO();
    private final AsistenciaDAO asistenciaDAO = new AsistenciaDAO();

    private final ObservableList<FilaAsistencia> filas = FXCollections.observableArrayList();
    private TableView<FilaAsistencia> tablaAsistencia;

    private ComboBox<String> cmbCurso;
    private DatePicker dpFecha;

    private Label lblResumenPresentes;
    private Label lblResumenAusentes;
    private Label lblResumenAtrasos;
    private Label lblResumenJustificados;

    public VBox getRoot() {
        VBox root = new VBox(14);

        HBox barraSuperior = crearBarraSuperior();
        HBox barraResumen = crearBarraResumen();
        VBox panelTabla = crearPanelTabla();
        VBox.setVgrow(panelTabla, Priority.ALWAYS);

        root.getChildren().addAll(barraSuperior, barraResumen, panelTabla);

        cargarCursos();
        cargarListaFecha();

        return root;
    }

    private HBox crearBarraSuperior() {
        HBox box = new HBox(10);
        box.getStyleClass().add("card");
        box.setAlignment(Pos.CENTER_LEFT);

        Label lblCurso = new Label("Curso:");
        lblCurso.getStyleClass().add("section-title");

        cmbCurso = new ComboBox<>();
        cmbCurso.setPrefWidth(170);

        Label lblFecha = new Label("Fecha:");
        lblFecha.getStyleClass().add("section-title");

        dpFecha = new DatePicker(LocalDate.now());
        dpFecha.setPrefWidth(145);

        Button btnCargar = new Button("Cargar Lista");
        btnCargar.getStyleClass().add("btn-secondary");

        Button btnTodosPresentes = new Button("Marcar Todos Presente");
        btnTodosPresentes.getStyleClass().add("btn-secondary");

        Region espaciador = new Region();
        HBox.setHgrow(espaciador, Priority.ALWAYS);

        Button btnGuardar = new Button("Guardar Asistencia");
        btnGuardar.getStyleClass().add("btn-primary");

        cmbCurso.setOnAction(e -> cargarListaFecha());
        dpFecha.setOnAction(e -> cargarListaFecha());
        btnCargar.setOnAction(e -> cargarListaFecha());

        btnTodosPresentes.setOnAction(e -> {
            for (FilaAsistencia f : filas) {
                f.setEstado("PRESENTE");
            }
            tablaAsistencia.refresh();
            actualizarResumen();
        });

        btnGuardar.setOnAction(e -> guardarAsistencia());

        box.getChildren().addAll(
                lblCurso, cmbCurso,
                lblFecha, dpFecha,
                btnCargar, btnTodosPresentes,
                espaciador,
                btnGuardar
        );
        return box;
    }

    private HBox crearBarraResumen() {
        HBox box = new HBox(16);
        box.getStyleClass().add("card");
        box.setAlignment(Pos.CENTER_LEFT);

        lblResumenPresentes = new Label("Presentes: 0");
        lblResumenAusentes = new Label("Ausentes: 0");
        lblResumenAtrasos = new Label("Atrasos: 0");
        lblResumenJustificados = new Label("Justificados: 0");

        lblResumenPresentes.getStyleClass().add("section-title");
        lblResumenAusentes.getStyleClass().add("section-title");
        lblResumenAtrasos.getStyleClass().add("section-title");
        lblResumenJustificados.getStyleClass().add("section-title");

        box.getChildren().addAll(
                lblResumenPresentes,
                lblResumenAusentes,
                lblResumenAtrasos,
                lblResumenJustificados
        );
        return box;
    }

    private VBox crearPanelTabla() {
        VBox box = new VBox(8);
        box.getStyleClass().add("card");

        Label lblTitulo = new Label("Pase de Lista");
        lblTitulo.getStyleClass().add("section-title");

        tablaAsistencia = new TableView<>(filas);
        tablaAsistencia.setEditable(true);
        VBox.setVgrow(tablaAsistencia, Priority.ALWAYS);

        TableColumn<FilaAsistencia, String> colRut = new TableColumn<>("RUT");
        colRut.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRut()));
        colRut.setPrefWidth(120);

        TableColumn<FilaAsistencia, String> colAlumno = new TableColumn<>("Alumno");
        colAlumno.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreAlumno()));
        colAlumno.setPrefWidth(220);

        TableColumn<FilaAsistencia, Double> colPct = new TableColumn<>("% Asist. Acum.");
        colPct.setCellValueFactory(c -> new SimpleDoubleProperty(c.getValue().getPorcentajeAcumulado()).asObject());
        colPct.setPrefWidth(125);
        colPct.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(String.format(Locale.US, "%.1f%%", item));
                    if (item < 85.0) {
                        setStyle("-fx-text-fill: #dc2626; -fx-font-weight: bold;");
                    } else {
                        setStyle("-fx-text-fill: #15803d; -fx-font-weight: bold;");
                    }
                }
            }
        });

        TableColumn<FilaAsistencia, String> colEstado = new TableColumn<>("Estado");
        colEstado.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getEstado()));
        colEstado.setPrefWidth(160);
        colEstado.setCellFactory(col -> new TableCell<>() {
            private final ComboBox<String> combo = new ComboBox<>(
                    FXCollections.observableArrayList("PRESENTE", "AUSENTE", "ATRASO", "JUSTIFICADO")
            );

            {
                combo.setMaxWidth(Double.MAX_VALUE);
                combo.setOnAction(e -> {
                    FilaAsistencia fila = getTableRow() != null ? getTableRow().getItem() : null;
                    if (fila != null && combo.getValue() != null) {
                        fila.setEstado(combo.getValue());
                        actualizarResumen();
                    }
                });
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    combo.setValue(item);
                    setGraphic(combo);
                }
            }
        });

        TableColumn<FilaAsistencia, String> colObs = new TableColumn<>("Observación");
        colObs.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getObservacion()));
        colObs.setCellFactory(TextFieldTableCell.forTableColumn());
        colObs.setOnEditCommit(ev -> {
            FilaAsistencia fila = ev.getRowValue();
            if (fila != null) {
                fila.setObservacion(ev.getNewValue() != null ? ev.getNewValue().trim() : "");
            }
        });
        colObs.setPrefWidth(320);

        tablaAsistencia.getColumns().addAll(colRut, colAlumno, colPct, colEstado, colObs);
        box.getChildren().addAll(lblTitulo, tablaAsistencia);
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
        } catch (SQLException e) {
            AlertaUtil.mostrarError("Error de BD", "No se pudieron cargar los cursos: " + e.getMessage());
        }
    }

    private void cargarListaFecha() {
        filas.clear();
        String curso = cmbCurso.getValue();
        LocalDate fecha = dpFecha.getValue();

        if (curso == null || curso.isBlank() || fecha == null) {
            actualizarResumen();
            return;
        }

        try {
            List<Alumno> alumnosCurso = alumnoDAO.buscarPorCursoYTexto(curso, null);
            List<Asistencia> registrosFecha = asistenciaDAO.listarPorCursoYFecha(curso, fecha);

            Map<Integer, Asistencia> mapaFecha = new HashMap<>();
            for (Asistencia a : registrosFecha) {
                mapaFecha.put(a.getAlumnoId(), a);
            }

            for (Alumno al : alumnosCurso) {
                if ("RETIRADO".equalsIgnoreCase(al.getEstado())) {
                    continue;
                }
                double pct = asistenciaDAO.calcularPorcentajeAsistencia(al.getId());
                Asistencia reg = mapaFecha.get(al.getId());

                String estado = (reg != null && reg.getEstado() != null) ? reg.getEstado() : "PRESENTE";
                String obs = (reg != null && reg.getObservacion() != null) ? reg.getObservacion() : "";

                filas.add(new FilaAsistencia(
                        al.getId(),
                        al.getRut(),
                        al.getNombreCompleto(),
                        curso,
                        pct,
                        estado,
                        obs
                ));
            }

            actualizarResumen();
        } catch (SQLException e) {
            AlertaUtil.mostrarError("Error de BD", "No se pudo cargar la asistencia: " + e.getMessage());
        }
    }

    private void guardarAsistencia() {
        String curso = cmbCurso.getValue();
        LocalDate fecha = dpFecha.getValue();

        if (curso == null || curso.isBlank() || fecha == null) {
            AlertaUtil.mostrarAdvertencia("Datos incompletos", "Selecciona un curso y una fecha.");
            return;
        }
        if (filas.isEmpty()) {
            AlertaUtil.mostrarAdvertencia("Sin alumnos", "No hay alumnos activos en el curso seleccionado.");
            return;
        }

        try {
            for (FilaAsistencia fila : filas) {
                Asistencia a = new Asistencia();
                a.setAlumnoId(fila.getAlumnoId());
                a.setCurso(curso);
                a.setFecha(fecha);
                a.setEstado(fila.getEstado());
                a.setObservacion(fila.getObservacion());
                asistenciaDAO.guardarOActualizar(a);
            }

            AlertaUtil.mostrarInfo("Asistencia guardada",
                    "Se guardó la asistencia del curso " + curso + " para el día " + fecha + ".");
            cargarListaFecha();
        } catch (SQLException e) {
            AlertaUtil.mostrarError("Error al guardar", "No se pudo registrar la asistencia: " + e.getMessage());
        }
    }

    private void actualizarResumen() {
        int presentes = 0;
        int ausentes = 0;
        int atrasos = 0;
        int justificados = 0;

        for (FilaAsistencia f : filas) {
            String est = f.getEstado() != null ? f.getEstado().toUpperCase() : "";
            switch (est) {
                case "PRESENTE":
                    presentes++;
                    break;
                case "AUSENTE":
                    ausentes++;
                    break;
                case "ATRASO":
                    atrasos++;
                    break;
                case "JUSTIFICADO":
                    justificados++;
                    break;
                default:
                    break;
            }
        }

        lblResumenPresentes.setText("Presentes: " + presentes);
        lblResumenAusentes.setText("Ausentes: " + ausentes);
        lblResumenAtrasos.setText("Atrasos: " + atrasos);
        lblResumenJustificados.setText("Justificados: " + justificados);
    }
}
