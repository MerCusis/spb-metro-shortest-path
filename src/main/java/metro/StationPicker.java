package metro;

import javafx.collections.FXCollections;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Выбор: сначала линия, затем станция
 */
final class StationPicker extends VBox {

    private static final int SPACING = 4;
    private static final int WIDTH = 230;

    private final List<Station> allStations;
    private final ComboBox<String> lineBox = new ComboBox<>();
    private final ComboBox<Station> stationBox = new ComboBox<>();

    /**
     * Создаёт компонент выбора станции
     *
     * @param stations все станции метро
     * @param title    подпись над списками, например «Откуда»
     */
    StationPicker(List<Station> stations, String title) {
        super(SPACING);
        this.allStations = stations;
        configureLineBox();
        configureStationBox();
        getChildren().addAll(new Label(title), lineBox, stationBox);
    }

    /**
     * Возвращает выбранную станцию. @return станция или {@code null}, если выбор не сделан
     */
    Station getSelected() {
        return stationBox.getValue();
    }

    /**
     * Выбирает станцию (и её линию) или сбрасывает выбор
     */
    void select(Station station) {
        lineBox.setValue(station == null ? null : station.line());
        stationBox.setValue(station);
    }

    /**
     * Заполняет список линий и подписывается на выбор линии.
     */
    private void configureLineBox() {
        lineBox.setItems(FXCollections.observableArrayList(lineNames()));
        lineBox.setPromptText("Линия");
        lineBox.setPrefWidth(WIDTH);
        lineBox.setOnAction(event -> showStationsOfSelectedLine());
    }

    /**
     * Настраивает список станций: пока линия не выбрана, он неактивен.
     */
    private void configureStationBox() {
        stationBox.setPromptText("Станция");
        stationBox.setPrefWidth(WIDTH);
        stationBox.setDisable(true);
    }

    /**
     * Названия линий в порядке их появления в данных.
     */
    private List<String> lineNames() {
        return allStations.stream()
                .map(Station::line)
                .distinct()
                .collect(Collectors.toList());
    }

    /**
     * Показывает в списке станций только станции выбранной линии.
     */
    private void showStationsOfSelectedLine() {
        String line = lineBox.getValue();
        List<Station> onLine = allStations.stream()
                .filter(s -> s.line().equals(line))
                .collect(Collectors.toList());
        stationBox.setItems(FXCollections.observableArrayList(onLine));
        stationBox.setValue(null);
        stationBox.setDisable(onLine.isEmpty());
    }
}
