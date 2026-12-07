/**
 * Запрещает создание экземпляров: класс содержит только статические методы.
 */

package metro;

import javafx.application.Application;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Arrays;

/**
 * Точка входа приложения. Открывает графическое окно,
 * с параметром {@code --console} работает в консоли
 */
public final class Main {

    private static final Logger log = LogManager.getLogger(Main.class);

    private Main() {
    }

    /**
     * Запускает приложение
     *
     * @param args аргументы командной строки; {@code --console} включает консольный режим
     */
    public static void main(String[] args) {
        log.info("Приложение запущено");
        if (Arrays.asList(args).contains(ConsoleRunner.FLAG)) {
            new ConsoleRunner(System.out).run(args);
        } else {
            Application.launch(MetroApp.class, args);
        }
        log.info("Приложение завершено");
    }
}