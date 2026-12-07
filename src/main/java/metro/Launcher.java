/**
 * Запрещает создание экземпляров: класс содержит только статические методы.
 */

package metro;

/**
 * Точка входа для запуска из jar файла
 */
public final class Launcher {
    private Launcher() {
    }

    /**
     * Передаёт управление основному классу приложения. @param args аргументы командной строки
     */
    public static void main(String[] args) {
        Main.main(args);
    }
}