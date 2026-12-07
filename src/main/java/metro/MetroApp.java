package metro;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * загружает граф метро и показывает главное окно
 */
public class MetroApp extends Application {

    private static final Logger log = LogManager.getLogger(MetroApp.class);
    private static final String TITLE = "Метро Санкт-Петербурга: кратчайший путь";
    private static final int WIDTH = 760;
    private static final int HEIGHT = 480;

    /**
     * Создаёт окно приложения
     *
     * @param stage главная сцена JavaFX
     */
    @Override
    public void start(Stage stage) {
        try {
            MetroGraph graph = new MetroLoader().loadDefault();
            MainView view = new MainView(new RouteSearchService(graph));
            stage.setTitle(TITLE);
            stage.setScene(new Scene(view, WIDTH, HEIGHT));
            stage.show();
            log.info("Окно приложения открыто");
        } catch (MetroDataException e) {
            log.error("Не удалось загрузить данные метро", e);
            showFatalError(e.getMessage());
        } catch (RuntimeException e) {
            log.error("Непредвиденная ошибка при запуске", e);
            showFatalError("Непредвиденная ошибка: " + e.getMessage());
        }
    }

    /**
     * Показывает окно с ошибкой и закрывает приложение
     */
    private void showFatalError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message);
        alert.setHeaderText("Не удалось загрузить данные метро");
        alert.showAndWait();
        Platform.exit();
    }
}
