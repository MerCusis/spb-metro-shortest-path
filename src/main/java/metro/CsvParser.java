package metro;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Запрещает создание экземпляров: класс содержит только статические методы.
 */

/**
 * Простой разборщик файлов с разделителем :
 * Первая строка считается заголовком, пустые строки и строки,
 * начинающиеся с #, пропускаются
 */
final class CsvParser {
    private static final String SEPARATOR = ";";
    private static final String COMMENT_PREFIX = "#";

    private CsvParser() {
    }

    /**
     * Читает csv и возвращает строкии данных в виде массивов значений.
     *
     * @param reader          источник данных
     * @param expectedColumns кол-во столбцов
     * @param source          имя файла
     * @return список строк данных
     * @throws MetroDataException если файл не читается
     */
    static List<String[]> parse(Reader reader, int expectedColumns, String source) {
        List<String> lines = readLines(reader, source);
        return IntStream.range(1, lines.size())
                .filter(i -> isDataLine(lines.get(i)))
                .mapToObj(i -> splitLine(lines.get(i), expectedColumns, source, i + 1))
                .collect(Collectors.toList());
    }

    /**
     * Читает все строки файла
     */
    private static List<String> readLines(Reader reader, String source) {
        try (BufferedReader buffered = new BufferedReader(reader)) {
            return buffered.lines().collect(Collectors.toList());
        } catch (IOException | UncheckedIOException e) {
            throw new MetroDataException("Не удалось прочитать файл " + source, e);
        }
    }

    /**
     * Проверяет, что строка содержит данные, а не пустая и не комментарий
     */
    private static boolean isDataLine(String line) {
        String trimmed = line.trim();
        return !trimmed.isEmpty() && !trimmed.startsWith(COMMENT_PREFIX);
    }

    /**
     * Разбивает строку на значения и проверяет их количество
     */
    private static String[] splitLine(String line, int expectedColumns, String source, int lineNumber) {
        String[] values = Arrays.stream(line.split(SEPARATOR, -1))
                .map(String::trim)
                .toArray(String[]::new);
        if (values.length != expectedColumns) {
            throw new MetroDataException(String.format(
                    "%s, строка %d: ожидалось столбцов %d, найдено %d",
                    source, lineNumber, expectedColumns, values.length));
        }
        return values;
    }
}
