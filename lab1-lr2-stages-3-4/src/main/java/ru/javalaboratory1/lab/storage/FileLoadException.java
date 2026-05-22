package ru.javalaboratory1.lab.storage;

/**
 * Ошибка работы с файлом данных (загрузка или сохранение).
 * Сообщение всегда понятное и на русском — его можно показывать пользователю
 * напрямую (в CLI или через Alert в UI), без stacktrace.
 */
public class FileLoadException extends RuntimeException {

    public FileLoadException(String message) {
        super(message);
    }
}
