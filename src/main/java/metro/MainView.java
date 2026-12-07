package metro;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Главное окно
 */
final class MainView extends VBox {

    private static final Logger log = LogManager.getLogger(MainView.class);

    private static final String ERROR_STYLE = "-fx-text-fill: #c0392b;";
    private static final String OK_STYLE = "-fx-text-fill: #1e8449;";

    private final RouteSearchService service;
    private final StationPicker fromPicker;
    private final StationPicker toPicker;
    private final TextArea resultArea = new TextArea();
    private final Label statusLabel = new Label();

    /**
     * Создаёт окно и наполняет его элементами управления.
     *
     * @param service сервис поиска маршрута
     */
    MainView(RouteSearchService service) {
        super(12);
        this.service = service;
        this.fromPicker = new StationPicker(service.stations(), "Откуда");
        this.toPicker = new StationPicker(service.stations(), "Куда");
        setPadding(new Insets(16));
        configureResultArea();
        getChildren().addAll(
                new Label("Кратчайший путь в метро Санкт-Петербурга"),
                buildSelectionPanel(),
                resultArea,
                statusLabel);
    }

    /**
     * Строит строку с выбором станций и кнопками
     */
    private HBox buildSelectionPanel() {
        HBox panel = new HBox(8, fromPicker, buildSwapButton(), toPicker, buildFindButton());
        panel.setAlignment(Pos.BOTTOM_LEFT);
        return panel;
    }

    /**
     * Создаёт кнопку обмена станций отправления и назначения
     */
    private Button buildSwapButton() {
        Button button = new Button("⇄");
        button.setOnAction(event -> swapStations());
        return button;
    }

    /**
     * Создаёт кнопку запуска поиска маршрута
     */
    private Button buildFindButton() {
        Button button = new Button("Найти маршрут");
        button.setDefaultButton(true);
        button.setOnAction(event -> findRoute());
        return button;
    }

    /**
     * Настраивает поле результата
     */
    private void configureResultArea() {
        resultArea.setEditable(false);
        resultArea.setWrapText(true);
        VBox.setVgrow(resultArea, Priority.ALWAYS);
    }

    /**
     * Меняет местами станции отправления и назначения
     */
    private void swapStations() {
        Station from = fromPicker.getSelected();
        fromPicker.select(toPicker.getSelected());
        toPicker.select(from);
    }

    /**
     * Ищет маршрут по выбранным станциям
     */
    private void findRoute() {
        try {
            Route route = service.search(fromPicker.getSelected(), toPicker.getSelected());
            showResult(route);
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (RuntimeException e) {
            log.error("Непредвиденная ошибка при поиске маршрута", e);
            showError("Непредвиденная ошибка, подробности в логе");
        }
    }

    /**
     * Показывает найденный маршрут и сообщение об успехе
     */
    private void showResult(Route route) {
        resultArea.setText(route.describe());
        statusLabel.setStyle(OK_STYLE);
        statusLabel.setText("Маршрут найден");
    }

    /**
     * Показывает сообщение об ошибке и очищает результат
     */
    private void showError(String message) {
        resultArea.clear();
        statusLabel.setStyle(ERROR_STYLE);
        statusLabel.setText(message);
    }
}