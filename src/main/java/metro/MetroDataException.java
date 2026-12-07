package metro;

/**
 * Ошибка загрузки или разбора данных метро
 */
public class MetroDataException extends RuntimeException {
    /**
     * Создаёт исключение с сообщением.
     *
     * @param message описание ошибки
     */
    public MetroDataException(String message) {
        super(message);
    }

    /**
     * Создаёт исключение с сообщением и причиной.
     *
     * @param message описание ошибки
     * @param cause   исходное исключение
     */
    public MetroDataException(String message, Throwable cause) {
        super(message, cause);
    }
}