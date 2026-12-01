package metro;

/**
 * Станция метро.
 *
 * @param id   уникальный номер станции, совпадает с индексом в матрице смежности
 * @param name название станции
 * @param line название линии, на которой находится станция
 */
public record Station(int id, String name, String line) {

    /**
     * Возвращает текстовое представление станции вида «Название (Линия)».
     *
     * @return строка с названием станции и линией
     */
    @Override
    public String toString() {
        return name + " (" + line + ")";
    }
}