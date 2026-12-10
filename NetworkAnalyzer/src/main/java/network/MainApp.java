package network;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import network.model.*;
import network.service.*;
import network.ui.NetworkCanvas;

import java.io.File;

public class MainApp extends Application {

    private NetworkData network = new NetworkData();
    private final TopologyRecognizer recognizer = new TopologyRecognizer();
    private final NetworkEvaluator evaluator = new NetworkEvaluator();
    private final NetworkStorageService storageService = new NetworkStorageService();

    private NetworkCanvas canvas;
    private Label topologyTypeLabel;
    private ComboBox<Node> nodeSelector;
    private ComboBox<Link> linkSelector;
    private TextField nodeCapInput;
    private TextField linkCapInput;
    private TextField linkTrafficInput;
    private TextArea reportArea;

    @Override
    public void start(Stage primaryStage) {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 13px;");

        // --- ЦЕНТРАЛЬНАЯ ПАНЕЛЬ: ВИЗУАЛИЗАЦИЯ (Требование 2) ---
        VBox centerPane = new VBox(8);
        centerPane.setPadding(new Insets(12));
        topologyTypeLabel = new Label("Распознанная топология: —");
        topologyTypeLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 15px; -fx-text-fill: #1a237e;");

        canvas = new NetworkCanvas(640, 560);
        StackPane canvasHolder = new StackPane(canvas);
        canvasHolder.setStyle("-fx-border-color: #cfd8dc; -fx-border-radius: 6; -fx-background-color: #ffffff; -fx-background-radius: 6;");
        centerPane.getChildren().addAll(topologyTypeLabel, canvasHolder);
        root.setCenter(centerPane);

        // --- ПРАВАЯ ПАНЕЛЬ: КОМПАКТНОЕ УПРАВЛЕНИЕ БЕЗ СКРОЛЛА ---
        VBox controls = new VBox(8);
        controls.setPadding(new Insets(12, 12, 12, 0));
        controls.setPrefWidth(410);

        // Блок 1: Топология и JSON
        Label sec1 = new Label("1. Топология СПД и JSON");
        sec1.setStyle("-fx-font-weight: bold; -fx-text-fill: #263238;");

        ComboBox<String> presetBox = new ComboBox<>();
        presetBox.getItems().addAll("Звезда", "Кольцо", "Полносвязная", "Шина (Цепочка)", "Ячеистая (Mesh)");
        presetBox.setValue("Звезда");
        presetBox.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(presetBox, Priority.ALWAYS);

        Button loadPresetBtn = new Button("Загрузить");
        loadPresetBtn.setOnAction(e -> {
            network = PresetFactory.create(presetBox.getValue());
            refreshUI();
        });
        HBox presetRow = new HBox(6, presetBox, loadPresetBtn);

        Button openJsonBtn = new Button("Открыть .JSON");
        Button saveJsonBtn = new Button("Сохранить .JSON");
        openJsonBtn.setMaxWidth(Double.MAX_VALUE);
        saveJsonBtn.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(openJsonBtn, Priority.ALWAYS);
        HBox.setHgrow(saveJsonBtn, Priority.ALWAYS);
        openJsonBtn.setOnAction(e -> handleLoadJson(primaryStage));
        saveJsonBtn.setOnAction(e -> handleSaveJson(primaryStage));
        HBox fileButtons = new HBox(6, openJsonBtn, saveJsonBtn);

        // Блок 3: Параметры узлов и линий
        Label sec3 = new Label("3. Параметры узлов и линий");
        sec3.setStyle("-fx-font-weight: bold; -fx-text-fill: #263238;");

        nodeSelector = new ComboBox<>();
        nodeSelector.setMaxWidth(Double.MAX_VALUE);
        nodeSelector.setOnAction(e -> {
            Node n = nodeSelector.getValue();
            if (n != null) nodeCapInput.setText(String.valueOf((int) n.getMaxThroughput()));
        });

        nodeCapInput = new TextField();
        nodeCapInput.setPromptText("Емкость узла (Мбит/с)");
        HBox.setHgrow(nodeCapInput, Priority.ALWAYS);
        Button updateNodeBtn = new Button("Обновить");
        updateNodeBtn.setOnAction(e -> handleUpdateNode());
        HBox nodeEditRow = new HBox(6, nodeCapInput, updateNodeBtn);

        linkSelector = new ComboBox<>();
        linkSelector.setMaxWidth(Double.MAX_VALUE);
        linkSelector.setOnAction(e -> {
            Link l = linkSelector.getValue();
            if (l != null) {
                linkCapInput.setText(String.valueOf((int) l.getCapacity()));
                linkTrafficInput.setText(String.valueOf((int) l.getTraffic()));
            }
        });

        linkCapInput = new TextField();
        linkCapInput.setPromptText("Емкость");
        linkCapInput.setPrefWidth(105);
        linkTrafficInput = new TextField();
        linkTrafficInput.setPromptText("Трафик");
        linkTrafficInput.setPrefWidth(105);
        HBox.setHgrow(linkCapInput, Priority.ALWAYS);
        HBox.setHgrow(linkTrafficInput, Priority.ALWAYS);

        Button updateLinkBtn = new Button("Обновить");
        updateLinkBtn.setOnAction(e -> handleUpdateLink());
        HBox linkEditRow = new HBox(6, linkCapInput, linkTrafficInput, updateLinkBtn);

        // Блок 4: Расчет оценки
        Label sec4 = new Label("4. Оценка оптимизации и реализации");
        sec4.setStyle("-fx-font-weight: bold; -fx-text-fill: #263238;");

        Button evaluateBtn = new Button("Рассчитать оценку СПД");
        evaluateBtn.setMaxWidth(Double.MAX_VALUE);
        evaluateBtn.setStyle("-fx-background-color: #1e88e5; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 7 12;");
        evaluateBtn.setOnAction(e -> handleEvaluate());

        reportArea = new TextArea();
        reportArea.setEditable(false);
        reportArea.setWrapText(true);
        reportArea.setStyle("-fx-font-family: 'Consolas', monospace; -fx-font-size: 12px;");
        VBox.setVgrow(reportArea, Priority.ALWAYS);

        controls.getChildren().addAll(
                sec1, presetRow, fileButtons,
                new Separator(),
                sec3,
                new Label("Узел коммутации:"), nodeSelector, nodeEditRow,
                new Label("Канал связи (Емкость / Трафик, Мбит/с):"), linkSelector, linkEditRow,
                new Separator(),
                sec4, evaluateBtn, reportArea
        );

        root.setRight(controls);

        network = PresetFactory.create("Звезда");
        refreshUI();
        handleEvaluate(); // Сразу показываем расчет при запуске

        primaryStage.setTitle("Программный комплекс анализа и оптимизации СПД");
        primaryStage.setScene(new Scene(root, 1080, 625));
        primaryStage.show();
    }

    private void handleSaveJson(Stage stage) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Сохранить топологию СПД");
        fileChooser.setInitialFileName("network_topology.json");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("JSON файлы (*.json)", "*.json"));

        File file = fileChooser.showSaveDialog(stage);
        if (file != null) {
            try {
                storageService.save(network, file);
                reportArea.setText("Топология успешно сохранена в файл:\n" + file.getName());
            } catch (Exception ex) {
                showAlert("Ошибка сохранения", "Не удалось записать файл: " + ex.getMessage());
            }
        }
    }

    private void handleLoadJson(Stage stage) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Загрузить топологию СПД");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("JSON файлы (*.json)", "*.json"));

        File file = fileChooser.showOpenDialog(stage);
        if (file != null) {
            try {
                network = storageService.load(file);
                refreshUI();
                handleEvaluate();
            } catch (Exception ex) {
                showAlert("Ошибка загрузки", "Не удалось прочитать JSON: " + ex.getMessage());
            }
        }
    }

    private void handleUpdateNode() {
        Node selected = nodeSelector.getValue();
        if (selected == null) return;
        try {
            double val = Double.parseDouble(nodeCapInput.getText());
            if (val <= 0) throw new NumberFormatException();
            selected.setMaxThroughput(val);
            refreshUI();
        } catch (NumberFormatException ex) {
            showAlert("Ошибка ввода", "Введите положительное число для пропускной способности узла.");
        }
    }

    private void handleUpdateLink() {
        Link selected = linkSelector.getValue();
        if (selected == null) return;
        try {
            double cap = Double.parseDouble(linkCapInput.getText());
            double traf = Double.parseDouble(linkTrafficInput.getText());
            if (cap <= 0 || traf < 0) throw new NumberFormatException();
            selected.setCapacity(cap);
            selected.setTraffic(traf);
            refreshUI();
        } catch (NumberFormatException ex) {
            showAlert("Ошибка ввода", "Проверьте корректность значений емкости и трафика.");
        }
    }

    private void handleEvaluate() {
        if (network.getLinks().isEmpty() || network.getNodes().isEmpty()) {
            reportArea.setText("Сеть пуста. Загрузите топологию для расчета.");
            return;
        }
        EvaluationReport report = evaluator.evaluate(network);
        reportArea.setText(report.formatText());
    }

    private void refreshUI() {
        Node prevNode = nodeSelector.getValue();
        Link prevLink = linkSelector.getValue();

        evaluator.recalculateNodeLoads(network);
        topologyTypeLabel.setText("Распознанная топология: " + recognizer.recognize(network));

        nodeSelector.getItems().setAll(network.getNodes());
        if (prevNode != null && network.getNodes().contains(prevNode)) {
            nodeSelector.setValue(prevNode);
        } else if (!network.getNodes().isEmpty()) {
            nodeSelector.getSelectionModel().selectFirst();
        }

        linkSelector.getItems().setAll(network.getLinks());
        if (prevLink != null && network.getLinks().contains(prevLink)) {
            linkSelector.setValue(prevLink);
        } else if (!network.getLinks().isEmpty()) {
            linkSelector.getSelectionModel().selectFirst();
        }

        canvas.render(network);
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}