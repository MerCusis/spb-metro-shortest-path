package metro;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
/**
 * Главное окно: выбор станций, кнопка поиска и вывод маршрута
 */
final class MainView extends VBox {

    private static final Logger log = LogManager.getLogger(MainView.class);

    private static final String ERROR_STYLE = "-fx-text-fill: #c0392b;";
    private static final String OK_STYLE = "-fx-text-fill: #1e8449;";
    private final RouteSearchService service;
    private final ComboBox<Station> fromBox = new ComboBox<>();
    private final ComboBox<Station> toBox = new ComboBox<>();
    private final TextArea resultArea = new TextArea();
    private final Label statusLabel = new Label();

    MainView(RouteSearchService service) {
        super(12);
        this.service = service;
        setPadding(new Insets(16));
        configureResultArea();
        getChildren().addAll(
                new Label("Кратчайший путь в метро Санкт-Петербурга"),
                buildSelectionPanel(),
                resultArea,
                statusLabel);
    }

    /** Строит строку с выбором станций */
    private HBox buildSelectionPanel() {
        configureBox(fromBox, "Откуда");
        configureBox(toBox, "Куда");
        HBox panel = new HBox(8, fromBox, buildSwapButton(), toBox, buildFindButton());
        panel.setAlignment(Pos.CENTER_LEFT);
        return panel;
    }

    /** Заполняет список станциями. */
    private void configureBox(ComboBox<Station> box, String prompt) {
        box.setItems(FXCollections.observableArrayList(service.stations()));
        box.setPromptText(prompt);
        box.setPrefWidth(250);
        box.setVisibleRowCount(15);
    }
    private Button buildSwapButton() {
        Button button = new Button("⇄");
        button.setOnAction(event -> swapStations());
        return button;
    }
    private Button buildFindButton() {
        Button button = new Button("Найти маршрут");
        button.setDefaultButton(true);
        button.setOnAction(event -> findRoute());
        return button;
    }
    private void configureResultArea() {
        resultArea.setEditable(false);
        resultArea.setWrapText(true);
        VBox.setVgrow(resultArea, Priority.ALWAYS);
    }

    /** Меняет местами станции отправления и назначения. */
    private void swapStations() {
        Station from = fromBox.getValue();
        fromBox.setValue(toBox.getValue());
        toBox.setValue(from);
    }
    /** Ищет маршрут по выбранным станциям */
    private void findRoute() {
        try {
            Route route = service.search(fromBox.getValue(), toBox.getValue());
            showResult(route);
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (RuntimeException e) {
            log.error("Непредвиденная ошибка при поиске маршрута", e);
            showError("Непредвиденная ошибка, подробности в логе");
        }
    }
    private void showResult(Route route) {
        resultArea.setText(route.describe());
        statusLabel.setStyle(OK_STYLE);
        statusLabel.setText("Маршрут найден");
    }
    private void showError(String message) {
        resultArea.clear();
        statusLabel.setStyle(ERROR_STYLE);
        statusLabel.setText(message);
    }
}