package org.example.practica6;

import javafx.application.Application;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleLongProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.util.*;

public class AppOrdenamientoFX extends Application {

    private static final String RUTA_DATASET_DEFAULT =
            "data/billboard_hot_100_spotify_audio_features_enriched.csv";

    private LectorCSV.DatosCSV datosCargados;

    private Label lblArchivo;
    private Label lblEstado;
    private ProgressIndicator progreso;

    private ComboBox<String> cmbColumna;
    private ComboBox<String> cmbTamano;
    private ComboBox<String> cmbAlgoritmo;
    private Button btnEjecutar;
    private Button btnLimpiar;

    private TableView<RegistroMusical> tablaDataset;
    private StackPane contenedorGrafica;
    private BarChart<String, Number> graficaColumna;
    private PieChart graficaPastel;
    private VBox panelInfoColumna;

    private TableView<ResultadoTiempo> tablaResultados;
    private ObservableList<ResultadoTiempo> listaResultados;
    private BarChart<String, Number> graficaTiempos;

    @Override
    public void start(Stage primaryStage) {
        BorderPane root = new BorderPane();

        root.setTop(crearBarraSuperior(primaryStage));
        root.setLeft(crearPanelOpciones());

        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        Tab tabDatos = new Tab("Datos del Dataset", crearPestanaDatos());
        Tab tabTiempos = new Tab("Tiempos de Ordenamiento", crearPestanaTiempos());

        tabPane.getTabs().addAll(tabDatos, tabTiempos);
        root.setCenter(tabPane);
        root.setBottom(crearBarraInferior());

        Scene scene = new Scene(root, 1180, 720);
        primaryStage.setTitle("Práctica 6 - Algoritmos de Ordenamiento");
        primaryStage.setScene(scene);
        primaryStage.show();

        cargarDatasetAutomatico();
    }

    private HBox crearBarraSuperior(Stage stage) {
        HBox barra = new HBox(12);
        barra.setPadding(new Insets(10, 14, 10, 14));
        barra.setAlignment(Pos.CENTER_LEFT);
        barra.setStyle("-fx-border-color: #CCCCCC; -fx-border-width: 0 0 1 0;");

        Label titulo = new Label("Práctica #6 - Ordenamientos");
        titulo.setFont(Font.font("System", FontWeight.BOLD, 16));

        Button btnCargar = new Button("Cargar CSV...");
        btnCargar.setOnAction(e -> seleccionarCSV(stage));

        lblArchivo = new Label("Sin archivo cargado");

        barra.getChildren().addAll(titulo, new Separator(javafx.geometry.Orientation.VERTICAL), btnCargar, lblArchivo);
        return barra;
    }

    private VBox crearPanelOpciones() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(14));
        panel.setPrefWidth(260);
        panel.setStyle("-fx-border-color: #CCCCCC; -fx-border-width: 0 1 0 0;");

        Label lblTitulo = new Label("Configuración");
        lblTitulo.setFont(Font.font("System", FontWeight.BOLD, 14));

        Label lblCol = new Label("Columna a ordenar:");
        cmbColumna = new ComboBox<>();
        cmbColumna.setMaxWidth(Double.MAX_VALUE);
        cmbColumna.setOnAction(e -> actualizarGraficaColumna());

        Label lblTam = new Label("Cantidad de datos (N):");
        cmbTamano = new ComboBox<>();
        cmbTamano.setMaxWidth(Double.MAX_VALUE);
        cmbTamano.getItems().addAll("1,000", "5,000", "10,000", "20,000", "Todos");
        cmbTamano.getSelectionModel().select("Todos");

        Label lblAlg = new Label("Método de ordenamiento:");
        cmbAlgoritmo = new ComboBox<>();
        cmbAlgoritmo.setMaxWidth(Double.MAX_VALUE);
        cmbAlgoritmo.getItems().add("Todos los métodos");
        cmbAlgoritmo.getItems().addAll(MetodosOrdenamiento.obtenerTodosLosMetodos());
        cmbAlgoritmo.getSelectionModel().selectFirst();

        btnEjecutar = new Button("Ordenar");
        btnEjecutar.setMaxWidth(Double.MAX_VALUE);
        btnEjecutar.setDisable(true);
        btnEjecutar.setOnAction(e -> ejecutarOrdenamiento());

        btnLimpiar = new Button("Limpiar resultados");
        btnLimpiar.setMaxWidth(Double.MAX_VALUE);
        btnLimpiar.setOnAction(e -> {
            listaResultados.clear();
            graficaTiempos.getData().clear();
        });

        panel.getChildren().addAll(
                lblTitulo,
                new Separator(),
                lblCol, cmbColumna,
                lblTam, cmbTamano,
                lblAlg, cmbAlgoritmo,
                new Separator(),
                btnEjecutar,
                btnLimpiar
        );
        return panel;
    }

    private VBox crearPestanaDatos() {
        VBox contenedor = new VBox(10);
        contenedor.setPadding(new Insets(10));

        HBox panelSuperior = new HBox(12);
        panelSuperior.setPrefHeight(245);

        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Valores / Rangos");
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Frecuencia");

        graficaColumna = new BarChart<>(xAxis, yAxis);
        graficaColumna.setTitle("Distribución de la columna");
        graficaColumna.setLegendVisible(false);
        graficaColumna.setAnimated(false);
        graficaColumna.setBarGap(0);
        graficaColumna.setCategoryGap(2);

        graficaPastel = new PieChart();
        graficaPastel.setTitle("Distribución booleana");
        graficaPastel.setAnimated(false);
        graficaPastel.setVisible(false);

        contenedorGrafica = new StackPane(graficaColumna, graficaPastel);
        HBox.setHgrow(contenedorGrafica, Priority.ALWAYS);

        panelInfoColumna = new VBox(6);
        panelInfoColumna.setPrefWidth(290);
        panelInfoColumna.setPadding(new Insets(10));
        panelInfoColumna.setStyle("-fx-background-color: #FAFAFA; -fx-border-color: #CCCCCC;");
        panelInfoColumna.getChildren().add(new Label("Seleccione una columna."));

        panelSuperior.getChildren().addAll(contenedorGrafica, panelInfoColumna);

        tablaDataset = new TableView<>();
        tablaDataset.setPlaceholder(new Label("Cargue el archivo CSV para ver los registros."));
        VBox.setVgrow(tablaDataset, Priority.ALWAYS);

        contenedor.getChildren().addAll(panelSuperior, tablaDataset);
        return contenedor;
    }

    private VBox crearPestanaTiempos() {
        VBox contenedor = new VBox(10);
        contenedor.setPadding(new Insets(10));

        listaResultados = FXCollections.observableArrayList();
        tablaResultados = new TableView<>(listaResultados);
        tablaResultados.setPrefHeight(230);

        TableColumn<ResultadoTiempo, String> colAlg = new TableColumn<>("Método");
        colAlg.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getAlgoritmo()));
        colAlg.setPrefWidth(160);

        TableColumn<ResultadoTiempo, String> colColumna = new TableColumn<>("Columna");
        colColumna.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getColumna()));
        colColumna.setPrefWidth(140);

        TableColumn<ResultadoTiempo, Number> colTam = new TableColumn<>("N");
        colTam.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getTamanoArreglo()));
        colTam.setPrefWidth(90);

        TableColumn<ResultadoTiempo, Number> colNs = new TableColumn<>("Tiempo (ns)");
        colNs.setCellValueFactory(d -> new SimpleLongProperty(d.getValue().getTiempoNanosegundos()));
        colNs.setPrefWidth(150);

        TableColumn<ResultadoTiempo, Number> colMs = new TableColumn<>("Tiempo (ms)");
        colMs.setCellValueFactory(d -> new SimpleDoubleProperty(
                Math.round(d.getValue().getTiempoMilisegundos() * 1000.0) / 1000.0));
        colMs.setPrefWidth(110);

        TableColumn<ResultadoTiempo, String> colMuestra = new TableColumn<>("Muestra ordenada");
        colMuestra.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getMuestraOrdenada()));
        colMuestra.setPrefWidth(250);

        tablaResultados.getColumns().addAll(colAlg, colColumna, colTam, colNs, colMs, colMuestra);

        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Método");
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Tiempo (ms)");

        graficaTiempos = new BarChart<>(xAxis, yAxis);
        graficaTiempos.setTitle("Comparación de tiempos de ejecución");
        graficaTiempos.setAnimated(false);
        VBox.setVgrow(graficaTiempos, Priority.ALWAYS);

        contenedor.getChildren().addAll(tablaResultados, graficaTiempos);
        return contenedor;
    }

    private HBox crearBarraInferior() {
        HBox barra = new HBox(8);
        barra.setPadding(new Insets(6, 12, 6, 12));
        barra.setAlignment(Pos.CENTER_LEFT);
        barra.setStyle("-fx-border-color: #CCCCCC; -fx-border-width: 1 0 0 0;");

        progreso = new ProgressIndicator();
        progreso.setPrefSize(16, 16);
        progreso.setVisible(false);

        lblEstado = new Label("Listo.");

        barra.getChildren().addAll(progreso, lblEstado);
        return barra;
    }

    private void cargarDatasetAutomatico() {
        File archivo = new File(RUTA_DATASET_DEFAULT);
        if (!archivo.exists()) {
            archivo = new File("billboard_hot_100_spotify_audio_features_enriched.csv");
        }
        if (archivo.exists()) {
            cargarDesdeArchivo(archivo);
        }
    }

    private void seleccionarCSV(Stage stage) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Seleccionar archivo CSV");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Archivos CSV (*.csv)", "*.csv"));
        File archivo = fileChooser.showOpenDialog(stage);

        if (archivo != null) {
            cargarDesdeArchivo(archivo);
        }
    }

    private void cargarDesdeArchivo(File archivo) {
        progreso.setVisible(true);
        lblEstado.setText("Cargando " + archivo.getName() + "...");

        Task<LectorCSV.DatosCSV> tarea = new Task<LectorCSV.DatosCSV>() {
            @Override
            protected LectorCSV.DatosCSV call() throws Exception {
                return LectorCSV.cargarArchivo(archivo);
            }
        };

        tarea.setOnSucceeded(e -> {
            datosCargados = tarea.getValue();
            mostrarDatosEnTabla(archivo.getName());
            progreso.setVisible(false);
            lblEstado.setText("Archivo cargado (" + datosCargados.getRegistros().size() + " filas).");
        });

        tarea.setOnFailed(e -> {
            progreso.setVisible(false);
            lblEstado.setText("Error al cargar CSV: " + tarea.getException().getMessage());
        });

        new Thread(tarea).start();
    }

    private void mostrarDatosEnTabla(String nombreArchivo) {
        List<String> encabezados = datosCargados.getEncabezados();
        List<RegistroMusical> registros = datosCargados.getRegistros();

        lblArchivo.setText(nombreArchivo + " (" + registros.size() + " filas, " + encabezados.size() + " columnas)");

        tablaDataset.getColumns().clear();
        for (int i = 0; i < encabezados.size(); i++) {
            final int colIndex = i;
            String nombreCol = encabezados.get(i);
            TableColumn<RegistroMusical, String> col = new TableColumn<>();
            col.setGraphic(crearEncabezadoColumna(nombreCol, colIndex, registros));
            col.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getValor(colIndex)));
            col.setPrefWidth(nombreCol.trim().equalsIgnoreCase("spotify_track_explicit") ? 195 : 165);
            tablaDataset.getColumns().add(col);
        }

        int limiteVista = Math.min(registros.size(), 5000);
        tablaDataset.setItems(FXCollections.observableArrayList(registros.subList(0, limiteVista)));

        cmbColumna.setItems(FXCollections.observableArrayList(encabezados));
        int indiceDefault = 0;
        for (int i = 0; i < encabezados.size(); i++) {
            String h = encabezados.get(i).toLowerCase();
            if (h.equals("danceability") || h.equals("tempo") || h.equals("energy")) {
                indiceDefault = i;
                break;
            }
        }
        cmbColumna.getSelectionModel().select(indiceDefault);
        btnEjecutar.setDisable(false);
    }

    private VBox crearEncabezadoColumna(String nombreCol, int colIdx, List<RegistroMusical> registros) {
        int total = registros.size();
        List<Double> numericos = new ArrayList<>();
        Map<String, Integer> frecuencias = new HashMap<>();
        int nulos = 0;

        for (RegistroMusical r : registros) {
            String val = r.getValor(colIdx);
            if (val == null || val.isEmpty() || val.equalsIgnoreCase("null") || val.equalsIgnoreCase("nan")) {
                nulos++;
                continue;
            }
            try {
                double d = Double.parseDouble(val);
                if (!Double.isNaN(d) && !Double.isInfinite(d)) {
                    numericos.add(d);
                }
            } catch (NumberFormatException ex) {
                frecuencias.put(val, frecuencias.getOrDefault(val, 0) + 1);
            }
        }

        String colLower = nombreCol.trim().toLowerCase();
        boolean esGraficaDuration = colLower.equals("spotify_track_duration_ms") || colLower.equals("spotify_track_duration");
        boolean esGraficaExplicit = colLower.equals("spotify_track_explicit");
        boolean esGraficaDanceability = colLower.equals("danceability");

        boolean esBooleana = numericos.isEmpty() && !frecuencias.isEmpty()
                && frecuencias.keySet().stream().allMatch(k -> k.equalsIgnoreCase("true") || k.equalsIgnoreCase("false"));
        boolean esNumerica = !esBooleana && numericos.size() > total * 0.5;

        VBox box = new VBox(3);
        box.setPadding(new Insets(4, 6, 4, 6));
        box.setPrefWidth(esGraficaExplicit ? 185 : 155);
        box.setPrefHeight(105);
        box.setAlignment(Pos.TOP_LEFT);

        String tipoTxt = esBooleana ? "boolean" : (esNumerica ? "double" : "string");

        Label lblNombre = new Label(nombreCol);
        lblNombre.setFont(Font.font("System", FontWeight.BOLD, 12));
        lblNombre.setMaxWidth(esGraficaExplicit ? 180 : 150);

        Label lblTipo = new Label(tipoTxt);
        lblTipo.setStyle("-fx-text-fill: #666666; -fx-font-size: 11px;");

        box.getChildren().addAll(lblNombre, lblTipo, new Separator());

        if (esBooleana) {
            int cntTrue = 0, cntFalse = 0;
            for (var e : frecuencias.entrySet()) {
                if (e.getKey().equalsIgnoreCase("true")) cntTrue += e.getValue();
                else cntFalse += e.getValue();
            }

            VBox statsBool = new VBox(2);
            HBox.setHgrow(statsBool, Priority.ALWAYS);
            statsBool.getChildren().addAll(
                    crearFilaResumen("true", String.format("%d (%.0f%%)", cntTrue, cntTrue * 100.0 / total), "#222222"),
                    crearFilaResumen("false", String.format("%d (%.0f%%)", cntFalse, cntFalse * 100.0 / total), "#222222"),
                    crearFilaResumen("[null]", String.format("%d (%.0f%%)", nulos, nulos * 100.0 / total), "#D93025")
            );

            if (esGraficaExplicit) {
                PieChart miniPie = new PieChart();
                miniPie.setLabelsVisible(false);
                miniPie.setLegendVisible(false);
                miniPie.setAnimated(false);
                miniPie.setStartAngle(90);
                miniPie.setMinSize(56, 56);
                miniPie.setPrefSize(56, 56);
                miniPie.setMaxSize(56, 56);
                miniPie.setStyle("-fx-padding: 0;");

                ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList();
                if (cntFalse > 0) pieData.add(new PieChart.Data("false", cntFalse));
                if (cntTrue > 0) pieData.add(new PieChart.Data("true", cntTrue));
                if (nulos > 0) pieData.add(new PieChart.Data("null", nulos));
                miniPie.setData(pieData);

                String[] tonosAzul = {"#1A73E8", "#4285F4", "#8AB4F8"};
                for (int i = 0; i < pieData.size(); i++) {
                    if (pieData.get(i).getNode() != null) {
                        pieData.get(i).getNode().setStyle("-fx-pie-color: " + tonosAzul[i % tonosAzul.length] + ";");
                    }
                }

                HBox filaExplicit = new HBox(6, miniPie, statsBool);
                filaExplicit.setAlignment(Pos.CENTER_LEFT);
                box.getChildren().add(filaExplicit);
            } else {
                box.getChildren().add(statsBool);
            }
        } else if (esNumerica) {
            double min = Collections.min(numericos);
            double max = Collections.max(numericos);

            String minStr = min >= 1000 ? String.format("%.1fk", min / 1000.0) : String.format("%.2f", min);
            String maxStr = max >= 1_000_000 ? String.format("%.2fm", max / 1_000_000.0)
                    : (max >= 1000 ? String.format("%.1fk", max / 1000.0) : String.format("%.2f", max));

            if (esGraficaDuration || esGraficaDanceability) {
                int bins = 10;
                int[] conteos = new int[bins];
                double ancho = (max - min) == 0 ? 1.0 : (max - min) / bins;
                int maxConteo = 1;
                for (double d : numericos) {
                    int bin = (int) ((d - min) / ancho);
                    if (bin >= bins) bin = bins - 1;
                    if (bin < 0) bin = 0;
                    conteos[bin]++;
                    if (conteos[bin] > maxConteo) maxConteo = conteos[bin];
                }

                HBox miniHist = new HBox(1);
                miniHist.setPrefHeight(34);
                miniHist.setAlignment(Pos.BOTTOM_LEFT);
                miniHist.setStyle("-fx-border-color: transparent transparent #CCCCCC transparent; -fx-border-width: 1;");
                for (int c : conteos) {
                    Region barra = new Region();
                    barra.setPrefWidth(13);
                    double alto = c == 0 ? 1 : Math.max(3, (c * 32.0) / maxConteo);
                    barra.setPrefHeight(alto);
                    barra.setMaxHeight(alto);
                    barra.setStyle("-fx-background-color: #4285F4;");
                    miniHist.getChildren().add(barra);
                }

                box.getChildren().addAll(miniHist, crearFilaResumen(minStr, maxStr, "#555555"));
            } else {
                if (nulos > 0) {
                    box.getChildren().add(crearFilaResumen("[null]", String.format("%.0f%%", nulos * 100.0 / total), "#D93025"));
                }
                box.getChildren().addAll(
                        crearFilaResumen("Min", minStr, "#222222"),
                        crearFilaResumen("Max", maxStr, "#222222")
                );
            }
        } else {
            var top = new ArrayList<>(frecuencias.entrySet());
            top.sort((a, b) -> b.getValue().compareTo(a.getValue()));

            double pctTop = top.isEmpty() ? 0 : (top.get(0).getValue() * 100.0 / total);

            if (nulos == 0 && pctTop < 1.0) {
                VBox unicoBox = new VBox(1);
                unicoBox.setAlignment(Pos.CENTER);
                unicoBox.setPadding(new Insets(6, 0, 4, 0));

                Label lblNum = new Label(String.valueOf(frecuencias.size()));
                lblNum.setFont(Font.font("System", FontWeight.BOLD, 16));
                Label lblSub = new Label("unique values");
                lblSub.setStyle("-fx-text-fill: #666666; -fx-font-size: 11px;");

                unicoBox.getChildren().addAll(lblNum, lblSub);
                box.getChildren().add(unicoBox);
            } else {
                if (nulos > 0) {
                    box.getChildren().add(crearFilaResumen("[null]", String.format("%.0f%%", nulos * 100.0 / total), "#D93025"));
                }
                int mostrar = (nulos > 0) ? 1 : 2;
                int acumulados = 0;
                for (int i = 0; i < Math.min(mostrar, top.size()); i++) {
                    String k = top.get(i).getKey();
                    int cnt = top.get(i).getValue();
                    acumulados += cnt;
                    if (k.length() > 14) k = k.substring(0, 14) + "...";
                    box.getChildren().add(crearFilaResumen(k, String.format("%.0f%%", cnt * 100.0 / total), "#222222"));
                }
                int otros = (total - nulos) - acumulados;
                if (otros > 0) {
                    box.getChildren().add(crearFilaResumen("Other (" + otros + ")",
                            String.format("%.0f%%", otros * 100.0 / total), "#666666"));
                }
            }
        }
        return box;
    }


    private HBox crearFilaResumen(String izq, String der, String colorIzq) {
        HBox fila = new HBox();
        fila.setMaxWidth(150);
        Label l1 = new Label(izq);
        l1.setStyle("-fx-font-size: 11px; -fx-text-fill: " + colorIzq + ";");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label l2 = new Label(der);
        l2.setStyle("-fx-font-size: 11px; -fx-text-fill: #444444;");
        fila.getChildren().addAll(l1, spacer, l2);
        return fila;
    }

    private void actualizarGraficaColumna() {
        if (datosCargados == null || datosCargados.getRegistros().isEmpty()
                || cmbColumna.getSelectionModel().getSelectedIndex() < 0) return;

        int colIdx = cmbColumna.getSelectionModel().getSelectedIndex();
        String nombreCol = cmbColumna.getSelectionModel().getSelectedItem();
        List<RegistroMusical> registros = datosCargados.getRegistros();
        int total = registros.size();

        List<Double> numericos = new ArrayList<>();
        Map<String, Integer> frecuencias = new HashMap<>();
        int nulos = 0;

        for (RegistroMusical r : registros) {
            String val = r.getValor(colIdx);
            if (val == null || val.isEmpty() || val.equalsIgnoreCase("null") || val.equalsIgnoreCase("nan")) {
                nulos++;
                continue;
            }
            try {
                double d = Double.parseDouble(val);
                if (!Double.isNaN(d) && !Double.isInfinite(d)) {
                    numericos.add(d);
                }
            } catch (NumberFormatException ex) {
                frecuencias.put(val, frecuencias.getOrDefault(val, 0) + 1);
            }
        }

        int validos = total - nulos;
        double pctValidos = (validos * 100.0) / total;
        double pctNulos = (nulos * 100.0) / total;

        boolean esBooleana = numericos.isEmpty() && !frecuencias.isEmpty()
                && frecuencias.keySet().stream().allMatch(k -> k.equalsIgnoreCase("true") || k.equalsIgnoreCase("false"));

        panelInfoColumna.getChildren().clear();
        Label lblCabecera = new Label(nombreCol);
        lblCabecera.setFont(Font.font("System", FontWeight.BOLD, 13));

        if (esBooleana) {
            graficaColumna.setVisible(false);
            graficaPastel.setVisible(true);
            graficaPastel.setTitle("Distribución: " + nombreCol);

            int cntTrue = 0, cntFalse = 0;
            for (Map.Entry<String, Integer> e : frecuencias.entrySet()) {
                if (e.getKey().equalsIgnoreCase("true")) cntTrue += e.getValue();
                else cntFalse += e.getValue();
            }

            ObservableList<PieChart.Data> pastelData = FXCollections.observableArrayList();
            if (cntFalse > 0) pastelData.add(new PieChart.Data(String.format("false (%d - %.0f%%)", cntFalse, cntFalse * 100.0 / total), cntFalse));
            if (cntTrue > 0) pastelData.add(new PieChart.Data(String.format("true (%d - %.0f%%)", cntTrue, cntTrue * 100.0 / total), cntTrue));
            if (nulos > 0) pastelData.add(new PieChart.Data(String.format("[null] (%d - %.0f%%)", nulos, pctNulos), nulos));
            graficaPastel.setData(pastelData);

            String[] coloresAzul = {"#1A73E8", "#4285F4", "#8AB4F8"};
            for (int i = 0; i < pastelData.size(); i++) {
                if (pastelData.get(i).getNode() != null) {
                    pastelData.get(i).getNode().setStyle("-fx-pie-color: " + coloresAzul[i % coloresAzul.length] + ";");
                }
            }

            Label lblDetalle = new Label(String.format(
                    "Tipo: boolean\nVálidos: %d (%.0f%%)  |  Nulos: %d (%.0f%%)\n\n" +
                            "false: %d (%.1f%%)\ntrue: %d (%.1f%%)\n[null]: %d (%.1f%%)",
                    validos, pctValidos, nulos, pctNulos,
                    cntFalse, cntFalse * 100.0 / total,
                    cntTrue, cntTrue * 100.0 / total,
                    nulos, pctNulos));
            panelInfoColumna.getChildren().addAll(lblCabecera, crearBarraCalidad(validos, nulos, total), lblDetalle);

        } else if (numericos.size() > total * 0.5) {
            graficaPastel.setVisible(false);
            graficaColumna.setVisible(true);
            graficaColumna.setTitle("Histograma: " + nombreCol);
            graficaColumna.setCategoryGap(1);

            Collections.sort(numericos);
            int m = numericos.size();
            double min = numericos.get(0);
            double q25 = numericos.get((int) (m * 0.25));
            double mediana = numericos.get((int) (m * 0.50));
            double q75 = numericos.get((int) (m * 0.75));
            double max = numericos.get(m - 1);

            double suma = 0;
            for (double d : numericos) suma += d;
            double media = suma / m;

            double sumaCuad = 0;
            for (double d : numericos) sumaCuad += Math.pow(d - media, 2);
            double desvStd = Math.sqrt(sumaCuad / m);

            int bins = 12;
            int[] conteos = new int[bins];
            double ancho = (max - min) == 0 ? 1.0 : (max - min) / bins;

            for (double d : numericos) {
                int bin = (int) ((d - min) / ancho);
                if (bin >= bins) bin = bins - 1;
                if (bin < 0) bin = 0;
                conteos[bin]++;
            }

            XYChart.Series<String, Number> serie = new XYChart.Series<>();
            graficaColumna.getData().clear();
            for (int i = 0; i < bins; i++) {
                double inicio = min + i * ancho;
                double fin = inicio + ancho;
                String etiqueta = (max > 1000)
                        ? String.format("%.0f-%.0f", inicio, fin)
                        : String.format("%.2f-%.2f", inicio, fin);
                serie.getData().add(new XYChart.Data<>(etiqueta, conteos[i]));
            }
            graficaColumna.getData().add(serie);
            for (XYChart.Data<String, Number> d : serie.getData()) {
                if (d.getNode() != null) d.getNode().setStyle("-fx-bar-fill: #1A73E8;");
            }

            Label lblDetalle = new Label(String.format(
                    "Tipo: double  |  Válidos: %d (%.0f%%)  |  Nulos: %d (%.0f%%)\n" +
                            "Media: %.3f   |   Desv. Estándar: %.3f\n" +
                            "Cuantiles -> Mín: %.2f | 25%%: %.2f | 50%%: %.2f | 75%%: %.2f | Máx: %.2f",
                    validos, pctValidos, nulos, pctNulos,
                    media, desvStd, min, q25, mediana, q75, max));
            lblDetalle.setWrapText(true);
            panelInfoColumna.getChildren().addAll(lblCabecera, crearBarraCalidad(validos, nulos, total), lblDetalle);

        } else {
            graficaPastel.setVisible(false);
            graficaColumna.setVisible(true);
            graficaColumna.setTitle("Distribución de categorías: " + nombreCol);
            graficaColumna.setCategoryGap(14);

            var top = new ArrayList<>(frecuencias.entrySet());
            top.sort((a, b) -> b.getValue().compareTo(a.getValue()));

            XYChart.Series<String, Number> serie = new XYChart.Series<>();
            graficaColumna.getData().clear();

            if (nulos > 0) {
                serie.getData().add(new XYChart.Data<>(String.format("[null] (%.0f%%)", pctNulos), nulos));
            }

            int limite = Math.min(5, top.size());
            int acumuladosTop = 0;
            for (int i = 0; i < limite; i++) {
                String clave = top.get(i).getKey();
                int cnt = top.get(i).getValue();
                acumuladosTop += cnt;
                if (clave.length() > 14) clave = clave.substring(0, 14) + "...";
                serie.getData().add(new XYChart.Data<>(clave, cnt));
            }

            int otros = validos - acumuladosTop;
            if (otros > 0) {
                serie.getData().add(new XYChart.Data<>(String.format("Otros (%.0f%%)", otros * 100.0 / total), otros));
            }

            graficaColumna.getData().add(serie);
            for (XYChart.Data<String, Number> d : serie.getData()) {
                if (d.getNode() != null) {
                    String color = d.getXValue().startsWith("[null]") ? "#D93025"
                            : (d.getXValue().startsWith("Otros") ? "#8AB4F8" : "#1A73E8");
                    d.getNode().setStyle("-fx-bar-fill: " + color + ";");
                }
            }

            String masComun = top.isEmpty() ? "N/A"
                    : String.format("%s (%.1f%%)", top.get(0).getKey(), top.get(0).getValue() * 100.0 / total);

            Label lblDetalle = new Label(String.format(
                    "Tipo: string\nVálidos: %d (%.0f%%)  |  Nulos: %d (%.0f%%)\n" +
                            "Valores únicos: %d\nMás común: %s",
                    validos, pctValidos, nulos, pctNulos, frecuencias.size(), masComun));
            lblDetalle.setWrapText(true);
            panelInfoColumna.getChildren().addAll(lblCabecera, crearBarraCalidad(validos, nulos, total), lblDetalle);
        }
    }

    private HBox crearBarraCalidad(int validos, int nulos, int total) {
        HBox barra = new HBox();
        barra.setPrefHeight(8);
        barra.setMaxWidth(260);
        double anchoTotal = 260.0;
        double anchoVal = total > 0 ? (validos * anchoTotal) / total : 0;
        double anchoNul = total > 0 ? (nulos * anchoTotal) / total : 0;

        Region regVal = new Region();
        regVal.setPrefWidth(anchoVal);
        regVal.setStyle("-fx-background-color: #1E8E3E;");

        Region regNul = new Region();
        regNul.setPrefWidth(anchoNul);
        regNul.setStyle("-fx-background-color: #D93025;");

        barra.getChildren().addAll(regVal, regNul);
        return barra;
    }

    private void ejecutarOrdenamiento() {
        if (datosCargados == null) return;

        int colIdx = cmbColumna.getSelectionModel().getSelectedIndex();
        String nombreCol = cmbColumna.getSelectionModel().getSelectedItem();
        String seleccionTam = cmbTamano.getSelectionModel().getSelectedItem();
        String seleccionAlg = cmbAlgoritmo.getSelectionModel().getSelectedItem();

        int nTotal = datosCargados.getRegistros().size();
        int nObjetivo = seleccionTam.equals("Todos")
                ? nTotal
                : Math.min(nTotal, Integer.parseInt(seleccionTam.replace(",", "")));

        String[] algoritmos = seleccionAlg.equals("Todos los métodos")
                ? MetodosOrdenamiento.obtenerTodosLosMetodos()
                : new String[]{seleccionAlg};

        btnEjecutar.setDisable(true);
        progreso.setVisible(true);

        Task<ResultadoTiempo[]> tarea = new Task<ResultadoTiempo[]>() {
            @Override
            protected ResultadoTiempo[] call() {
                List<RegistroMusical> subLista = datosCargados.getRegistros().subList(0, nObjetivo);
                boolean esNumerica = esColumnaNumerica(subLista, colIdx);
                List<ResultadoTiempo> resultados = new ArrayList<>();

                if (esNumerica) {
                    double[] arreglo = new double[nObjetivo];
                    for (int i = 0; i < nObjetivo; i++) {
                        String val = subLista.get(i).getValor(colIdx);
                        try {
                            arreglo[i] = (val == null || val.isEmpty()) ? 0.0 : Double.parseDouble(val);
                        } catch (NumberFormatException ex) {
                            arreglo[i] = 0.0;
                        }
                    }

                    for (String alg : algoritmos) {
                        updateMessage("Ordenando con " + alg + " (" + nObjetivo + " datos)...");
                        resultados.add(MetodosOrdenamiento.medirNumerico(alg, nombreCol, arreglo));
                    }
                } else {
                    String[] arreglo = new String[nObjetivo];
                    for (int i = 0; i < nObjetivo; i++) {
                        String val = subLista.get(i).getValor(colIdx);
                        arreglo[i] = (val == null) ? "" : val;
                    }

                    for (String alg : algoritmos) {
                        updateMessage("Ordenando con " + alg + " (" + nObjetivo + " datos)...");
                        resultados.add(MetodosOrdenamiento.medirTexto(alg, nombreCol, arreglo));
                    }
                }
                return resultados.toArray(new ResultadoTiempo[0]);
            }
        };

        lblEstado.textProperty().bind(tarea.messageProperty());

        tarea.setOnSucceeded(e -> {
            lblEstado.textProperty().unbind();
            ResultadoTiempo[] nuevos = tarea.getValue();
            listaResultados.addAll(nuevos);
            actualizarGraficaTiempos();
            btnEjecutar.setDisable(false);
            progreso.setVisible(false);
            lblEstado.setText("Ordenamiento completado (" + nuevos.length + " ejecución/es).");
        });

        tarea.setOnFailed(e -> {
            lblEstado.textProperty().unbind();
            btnEjecutar.setDisable(false);
            progreso.setVisible(false);
            lblEstado.setText("Error al ordenar: " + tarea.getException().getMessage());
        });

        new Thread(tarea).start();
    }

    private void actualizarGraficaTiempos() {
        graficaTiempos.getData().clear();
        Map<String, XYChart.Series<String, Number>> seriesPorGrupo = new LinkedHashMap<>();

        for (ResultadoTiempo r : listaResultados) {
            String grupo = r.getColumna() + " (N=" + r.getTamanoArreglo() + ")";
            XYChart.Series<String, Number> serie = seriesPorGrupo.computeIfAbsent(grupo, k -> {
                XYChart.Series<String, Number> s = new XYChart.Series<>();
                s.setName(k);
                return s;
            });
            serie.getData().add(new XYChart.Data<>(r.getAlgoritmo(), r.getTiempoMilisegundos()));
        }

        graficaTiempos.getData().addAll(seriesPorGrupo.values());
    }

    private boolean esColumnaNumerica(List<RegistroMusical> registros, int colIdx) {
        int validos = 0;
        int numericos = 0;
        for (RegistroMusical r : registros) {
            String val = r.getValor(colIdx);
            if (val == null || val.isEmpty() || val.equalsIgnoreCase("null") || val.equalsIgnoreCase("nan")) {
                continue;
            }
            validos++;
            try {
                double d = Double.parseDouble(val);
                if (!Double.isNaN(d) && !Double.isInfinite(d)) {
                    numericos++;
                }
            } catch (NumberFormatException ignored) {
            }
        }
        return validos > 0 && numericos > validos * 0.5;
    }

    public static void main(String[] args) {
        launch(args);
    }
}