package com.company.huginn_class;

import com.company.huginn_class.vista.PanelAlumnos;
import com.company.huginn_class.vista.PanelAsistencias;
import com.company.huginn_class.vista.PanelDashboard;
import com.company.huginn_class.vista.PanelNotas;
import com.company.huginn_class.vista.PanelObservaciones;
import java.net.URL;
import java.util.Arrays;
import java.util.List;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class App extends Application {

    private StackPane contenedorCentral;
    private Label lblTituloVista;
    private Stage stagePrincipal;

    private Button btnDashboard;
    private Button btnAlumnos;
    private Button btnAsistencias;
    private Button btnNotas;
    private Button btnObservaciones;

    @Override
    public void start(Stage stage) {
        this.stagePrincipal = stage;

        BorderPane root = new BorderPane();
        root.getStyleClass().add("root-pane");

        VBox sidebar = crearSidebar();
        root.setLeft(sidebar);

        BorderPane contenidoDerecha = new BorderPane();

        lblTituloVista = new Label("Dashboard - HUGINN CLASS");
        lblTituloVista.getStyleClass().add("header-title");

        VBox header = new VBox(lblTituloVista);
        header.getStyleClass().add("header-bar");
        header.setPadding(new Insets(14, 24, 14, 24));
        contenidoDerecha.setTop(header);

        contenedorCentral = new StackPane();
        contenedorCentral.setPadding(new Insets(18));
        contenidoDerecha.setCenter(contenedorCentral);

        root.setCenter(contenidoDerecha);

        Scene scene = new Scene(root, 1180, 720);
        URL cssUrl = getClass().getResource("/css/estilos.css");
        if (cssUrl == null) {
            System.err.println("ADVERTENCIA: No se encontró /css/estilos.css en resources.");
        } else {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        activarVista(btnDashboard, "Dashboard - HUGINN CLASS", crearDashboard());

        stage.setTitle("HUGINN CLASS - Registro Estudiantil");
        stage.setMinWidth(960);
        stage.setMinHeight(620);
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.show();
    }

    private VBox crearSidebar() {
        VBox sidebar = new VBox(8);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(225);
        sidebar.setPadding(new Insets(20, 14, 20, 14));

        Label lblMarca = new Label("HUGINN CLASS");
        lblMarca.getStyleClass().add("sidebar-brand");

        btnDashboard = crearBotonNav("Dashboard");
        btnAlumnos = crearBotonNav("Alumnos");
        btnAsistencias = crearBotonNav("Asistencias");
        btnNotas = crearBotonNav("Notas (1.0 - 7.0)");
        btnObservaciones = crearBotonNav("Observaciones");

        btnDashboard.setOnAction(e -> activarVista(
                btnDashboard, "Dashboard - HUGINN CLASS", crearDashboard()));

        btnAlumnos.setOnAction(e -> activarVista(
                btnAlumnos, "Gestión de Alumnos", new PanelAlumnos(stagePrincipal).getRoot()));

        btnAsistencias.setOnAction(e -> activarVista(
                btnAsistencias, "Control de Asistencia", new PanelAsistencias().getRoot()));

        btnNotas.setOnAction(e -> activarVista(
                btnNotas, "Registro de Calificaciones", new PanelNotas().getRoot()));

        btnObservaciones.setOnAction(e -> activarVista(
                btnObservaciones, "Bitácora de Observaciones", new PanelObservaciones().getRoot()));

        Region espaciador = new Region();
        VBox.setVgrow(espaciador, Priority.ALWAYS);

        Label lblFooter = new Label("PostgreSQL 17");
        lblFooter.getStyleClass().add("sidebar-footer");

        sidebar.getChildren().addAll(
                lblMarca,
                btnDashboard,
                btnAlumnos,
                btnAsistencias,
                btnNotas,
                btnObservaciones,
                espaciador,
                lblFooter
        );
        return sidebar;
    }

    private ScrollPane crearDashboard() {
        return new PanelDashboard(modulo -> {
            switch (modulo) {
                case "ASISTENCIAS":
                    activarVista(btnAsistencias, "Control de Asistencia", new PanelAsistencias().getRoot());
                    break;
                case "NOTAS":
                    activarVista(btnNotas, "Registro de Calificaciones", new PanelNotas().getRoot());
                    break;
                case "OBSERVACIONES":
                    activarVista(btnObservaciones, "Bitácora de Observaciones", new PanelObservaciones().getRoot());
                    break;
                default:
                    break;
            }
        }).getRoot();
    }

    private Button crearBotonNav(String texto) {
        Button btn = new Button(texto);
        btn.getStyleClass().add("nav-btn");
        btn.setMaxWidth(Double.MAX_VALUE);
        return btn;
    }

    private void activarVista(Button botonActivo, String titulo, Node vista) {
        lblTituloVista.setText(titulo);
        contenedorCentral.getChildren().setAll(vista);

        List<Button> botones = Arrays.asList(
                btnDashboard, btnAlumnos, btnAsistencias, btnNotas, btnObservaciones);
        for (Button b : botones) {
            if (b != null) {
                b.getStyleClass().remove("nav-btn-active");
            }
        }
        if (botonActivo != null && !botonActivo.getStyleClass().contains("nav-btn-active")) {
            botonActivo.getStyleClass().add("nav-btn-active");
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}